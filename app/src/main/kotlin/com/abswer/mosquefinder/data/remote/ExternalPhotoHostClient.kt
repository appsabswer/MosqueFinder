package com.abswer.mosquefinder.data.remote

import android.util.Base64
import com.abswer.mosquefinder.data.local.MediaHostConfig
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class UploadedPhotoUrls(
  val primaryUrl: String,
  val mirrorUrl: String,
)

/**
 * Pure URL and path helpers for GitHub / GitLab external photo hosting, kept side-effect free
 * so they can run directly under JVM unit tests.
 */
object ExternalPhotoHostUrls {
  private val safeMosqueIdRegex = Regex("^[a-zA-Z0-9_-]{1,128}$")

  fun validateMosqueId(mosqueId: String): String {
    val clean = mosqueId.trim()
    require(safeMosqueIdRegex.matches(clean)) { "অবৈধ মসজিদ আইডি।" }
    return clean
  }

  fun parseGitHubOwnerAndRepo(ownerInput: String, repoInput: String): Pair<String, String> {
    val cleanRepoInput = repoInput.trim().trim('/')
    val cleanOwnerInput = ownerInput.trim().trim('/')
    if (cleanOwnerInput.contains('/') && cleanRepoInput.isBlank()) {
      val parts = cleanOwnerInput.split('/').filter { it.isNotBlank() }
      if (parts.size >= 2) return parts[parts.size - 2] to parts[parts.size - 1]
    }
    if (cleanRepoInput.contains('/')) {
      val parts = cleanRepoInput.split('/').filter { it.isNotBlank() }
      if (parts.size >= 2) return parts[parts.size - 2] to parts[parts.size - 1]
    }
    return cleanOwnerInput to cleanRepoInput
  }

  fun photoRepoPath(mosqueId: String): String = "photos/${validateMosqueId(mosqueId)}.webp"

  fun buildJsDelivrUrl(owner: String, repo: String, ref: String, path: String): String =
    "https://cdn.jsdelivr.net/gh/${owner.trim()}/${repo.trim()}@${ref.trim()}/${path.trimStart('/')}"

  fun buildRawGitHubUrl(owner: String, repo: String, ref: String, path: String): String =
    "https://raw.githubusercontent.com/${owner.trim()}/${repo.trim()}/${ref.trim()}/${path.trimStart('/')}"

  fun encodePathSegment(value: String): String =
    URLEncoder.encode(value.trim(), "UTF-8").replace("+", "%20")

  fun buildGitLabRawUrl(
    baseUrl: String,
    projectPathWithNamespace: String,
    ref: String,
    path: String,
  ): String {
    val cleanBase = baseUrl.trim().trimEnd('/')
    val cleanProj = projectPathWithNamespace.trim().trim('/')
    return "$cleanBase/$cleanProj/-/raw/${ref.trim()}/${path.trimStart('/')}"
  }

  fun fallbackUrlsForDownload(primaryUrl: String, mirrorUrl: String): List<String> =
    buildList {
      val seen = mutableSetOf<String>()
      fun addIfHttps(url: String) {
        val clean = url.trim()
        if (clean.startsWith("https://") && seen.add(clean)) add(clean)
      }
      addIfHttps(primaryUrl)
      addIfHttps(mirrorUrl)
      // Derive raw.githubusercontent.com fallback automatically if a jsDelivr GitHub URL fails
      val prefix = "https://cdn.jsdelivr.net/gh/"
      if (primaryUrl.startsWith(prefix)) {
        val tail = primaryUrl.removePrefix(prefix)
        val atIdx = tail.indexOf('@')
        val slashAfterRef = if (atIdx >= 0) tail.indexOf('/', atIdx) else -1
        if (atIdx > 0 && slashAfterRef > atIdx) {
          val ownerRepo = tail.substring(0, atIdx)
          val ref = tail.substring(atIdx + 1, slashAfterRef)
          val filePath = tail.substring(slashAfterRef + 1)
          addIfHttps("https://raw.githubusercontent.com/$ownerRepo/$ref/$filePath")
        }
      }
    }
}

/**
 * REST client for uploading, verifying, deleting, and downloading mosque WebP photos
 * on GitHub (primary CDN) and GitLab (optional automatic mirror) without Firebase Storage.
 */
@Singleton
class ExternalPhotoHostClient @Inject constructor(
  private val json: Json,
) {
  companion object {
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_DOWNLOAD_BYTES = 2 * 1024 * 1024 // 2 MB defensive cap
  }

  suspend fun testConnection(config: MediaHostConfig): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val (owner, repo) =
          ExternalPhotoHostUrls.parseGitHubOwnerAndRepo(config.githubOwner, config.githubRepo)
        require(owner.isNotBlank() && repo.isNotBlank() && config.githubToken.isNotBlank()) {
          "GitHub Owner, Repository এবং Token পূরণ করুন।"
        }

        val ghUrl = "https://api.github.com/repos/$owner/$repo"
        val ghRes = requestJson("GET", ghUrl, gitHubHeaders(config.githubToken), null)
        if (ghRes.code !in 200..299) {
          error("GitHub সংযোগ ব্যর্থ (HTTP ${ghRes.code}) — Repo বা Token যাচাই করুন।")
        }
        val pushAllowed =
          runCatching {
            json.parseToJsonElement(ghRes.body).jsonObject["permissions"]?.jsonObject?.get("push")
              ?.jsonPrimitive?.booleanOrNull
          }.getOrNull()
        if (pushAllowed == false) {
          error("এই GitHub Token-এ '$owner/$repo'-তে Write/Push অনুমতি নেই।")
        }

        val sb = StringBuilder("GitHub ($owner/$repo) সংযোগ সফল")
        if (config.isGitLabConfigured) {
          val glProjPath = verifyGitLabProject(config)
          sb.append(" • GitLab ($glProjPath) সংযোগ সফল")
        }
        sb.toString()
      }
    }

  suspend fun uploadMosquePhoto(
    mosqueId: String,
    webpBytes: ByteArray,
    config: MediaHostConfig,
  ): UploadedPhotoUrls =
    withContext(Dispatchers.IO) {
      require(webpBytes.isNotEmpty()) { "খালি ছবি আপলোড করা যাবে না।" }
      val (owner, repo) =
        ExternalPhotoHostUrls.parseGitHubOwnerAndRepo(config.githubOwner, config.githubRepo)
      require(owner.isNotBlank() && repo.isNotBlank() && config.githubToken.isNotBlank()) {
        "GitHub কনফিগারেশন অসম্পূর্ণ।"
      }

      val path = ExternalPhotoHostUrls.photoRepoPath(mosqueId)
      val branch = config.githubBranch.trim().ifBlank { "main" }
      val base64Content = Base64.encodeToString(webpBytes, Base64.NO_WRAP)

      // Fetch existing SHA (retrying once on HTTP 409 conflict if concurrent commits shift HEAD)
      val putUrl = "https://api.github.com/repos/$owner/$repo/contents/$path"
      var putRes: HttpRes? = null
      for (attempt in 0..1) {
        val existingSha = fetchGitHubFileSha(owner, repo, branch, path, config.githubToken)
        val putBody =
          buildJsonObject {
            put("message", "Upload mosque photo $mosqueId")
            put("content", base64Content)
            put("branch", branch)
            if (!existingSha.isNullOrBlank()) {
              put("sha", existingSha)
            }
          }.toString()
        putRes = requestJson("PUT", putUrl, gitHubHeaders(config.githubToken), putBody)
        if (putRes.code != 409) break
      }
      val finalPut = putRes ?: error("GitHub-এ ছবি আপলোড সম্পন্ন হয়নি।")
      if (finalPut.code !in 200..299) {
        val msg = extractGitHubErrorMessage(finalPut.body) ?: "HTTP ${finalPut.code}"
        error("GitHub-এ ছবি আপলোড ব্যর্থ: $msg")
      }

      val commitSha =
        runCatching {
          json.parseToJsonElement(finalPut.body).jsonObject["commit"]?.jsonObject?.get("sha")
            ?.jsonPrimitive?.content
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: branch

      val rawGhUrl = ExternalPhotoHostUrls.buildRawGitHubUrl(owner, repo, commitSha, path)
      val primaryUrl =
        if (config.useJsDelivrCdn) {
          ExternalPhotoHostUrls.buildJsDelivrUrl(owner, repo, commitSha, path)
        } else {
          rawGhUrl
        }

      val mirrorUrl =
        if (config.isGitLabConfigured) {
          uploadToGitLab(
            mosqueId = mosqueId,
            path = path,
            base64Content = base64Content,
            config = config,
          )
        } else {
          rawGhUrl
        }

      UploadedPhotoUrls(primaryUrl = primaryUrl, mirrorUrl = mirrorUrl)
    }

  suspend fun deleteMosquePhotoBestEffort(
    mosqueId: String,
    config: MediaHostConfig,
  ) = withContext(Dispatchers.IO) {
    val path = runCatching { ExternalPhotoHostUrls.photoRepoPath(mosqueId) }.getOrNull() ?: return@withContext
    if (config.isGitHubConfigured) {
      runCatching {
        val (owner, repo) =
          ExternalPhotoHostUrls.parseGitHubOwnerAndRepo(config.githubOwner, config.githubRepo)
        val branch = config.githubBranch.trim().ifBlank { "main" }
        val sha = fetchGitHubFileSha(owner, repo, branch, path, config.githubToken)
        if (!sha.isNullOrBlank()) {
          val body =
            buildJsonObject {
              put("message", "Remove mosque photo $mosqueId")
              put("sha", sha)
              put("branch", branch)
            }.toString()
          requestJson(
            "DELETE",
            "https://api.github.com/repos/$owner/$repo/contents/$path",
            gitHubHeaders(config.githubToken),
            body,
          )
        }
      }
    }
    if (config.isGitLabConfigured) {
      runCatching {
        val encodedProj = ExternalPhotoHostUrls.encodePathSegment(config.gitlabProject)
        val encodedPath = ExternalPhotoHostUrls.encodePathSegment(path)
        val branch = config.gitlabBranch.trim().ifBlank { "main" }
        val body =
          buildJsonObject {
            put("branch", branch)
            put("commit_message", "Remove mosque photo $mosqueId")
          }.toString()
        requestJson(
          "DELETE",
          "${config.gitlabBaseUrl.trimEnd('/')}/api/v4/projects/$encodedProj/repository/files/$encodedPath",
          gitLabHeaders(config.gitlabToken),
          body,
        )
      }
    }
  }

  suspend fun downloadPhotoBytes(
    primaryUrl: String,
    mirrorUrl: String,
  ): ByteArray? =
    withContext(Dispatchers.IO) {
      val urls = ExternalPhotoHostUrls.fallbackUrlsForDownload(primaryUrl, mirrorUrl)
      for (candidate in urls) {
        val downloaded = fetchBytes(candidate)
        if (downloaded != null && downloaded.isNotEmpty()) {
          return@withContext downloaded
        }
      }
      null
    }

  private fun verifyGitLabProject(config: MediaHostConfig): String {
    val base = config.gitlabBaseUrl.trimEnd('/')
    val encodedProj = ExternalPhotoHostUrls.encodePathSegment(config.gitlabProject)
    val res = requestJson("GET", "$base/api/v4/projects/$encodedProj", gitLabHeaders(config.gitlabToken), null)
    if (res.code !in 200..299) {
      error("GitLab সংযোগ ব্যর্থ (HTTP ${res.code}) — Project ID বা Token যাচাই করুন।")
    }
    return runCatching {
      json.parseToJsonElement(res.body).jsonObject["path_with_namespace"]?.jsonPrimitive?.content
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: config.gitlabProject
  }

  private fun uploadToGitLab(
    mosqueId: String,
    path: String,
    base64Content: String,
    config: MediaHostConfig,
  ): String {
    val base = config.gitlabBaseUrl.trimEnd('/')
    val projectPathWithNs = verifyGitLabProject(config)
    val encodedProj = ExternalPhotoHostUrls.encodePathSegment(config.gitlabProject)
    val encodedPath = ExternalPhotoHostUrls.encodePathSegment(path)
    val branch = config.gitlabBranch.trim().ifBlank { "main" }

    val checkUrl = "$base/api/v4/projects/$encodedProj/repository/files/$encodedPath?ref=$branch"
    val existsRes = requestJson("GET", checkUrl, gitLabHeaders(config.gitlabToken), null)
    val method = if (existsRes.code in 200..299) "PUT" else "POST"

    val body =
      buildJsonObject {
        put("branch", branch)
        put("encoding", "base64")
        put("content", base64Content)
        put("commit_message", "Mirror mosque photo $mosqueId")
      }.toString()

    val fileUrl = "$base/api/v4/projects/$encodedProj/repository/files/$encodedPath"
    val pushRes = requestJson(method, fileUrl, gitLabHeaders(config.gitlabToken), body)
    if (pushRes.code !in 200..299) {
      error("GitLab মিরর আপলোড ব্যর্থ (HTTP ${pushRes.code})")
    }

    return ExternalPhotoHostUrls.buildGitLabRawUrl(
      baseUrl = base,
      projectPathWithNamespace = projectPathWithNs,
      ref = branch,
      path = path,
    )
  }

  private fun fetchGitHubFileSha(
    owner: String,
    repo: String,
    branch: String,
    path: String,
    token: String,
  ): String? {
    val url = "https://api.github.com/repos/$owner/$repo/contents/$path?ref=${ExternalPhotoHostUrls.encodePathSegment(branch)}"
    val res = requestJson("GET", url, gitHubHeaders(token), null)
    if (res.code == 404) return null
    if (res.code !in 200..299) {
      val msg = extractGitHubErrorMessage(res.body) ?: "HTTP ${res.code}"
      error("GitHub ফাইল যাচাই ব্যর্থ: $msg")
    }
    return runCatching {
      val elem = json.parseToJsonElement(res.body)
      (elem as? JsonObject)?.get("sha")?.jsonPrimitive?.content
    }.getOrNull()
  }

  private fun extractGitHubErrorMessage(body: String): String? =
    runCatching {
      json.parseToJsonElement(body).jsonObject["message"]?.jsonPrimitive?.content
    }.getOrNull()

  private fun gitHubHeaders(token: String): Map<String, String> =
    mapOf(
      "Authorization" to "Bearer $token",
      "Accept" to "application/vnd.github+json",
      "X-GitHub-Api-Version" to "2022-11-28",
      "User-Agent" to "MosqueFinder-Android",
      "Content-Type" to "application/json; charset=utf-8",
    )

  private fun gitLabHeaders(token: String): Map<String, String> =
    mapOf(
      "PRIVATE-TOKEN" to token,
      "User-Agent" to "MosqueFinder-Android",
      "Content-Type" to "application/json; charset=utf-8",
    )

  private data class HttpRes(val code: Int, val body: String)

  private fun requestJson(
    method: String,
    urlStr: String,
    headers: Map<String, String>,
    jsonBody: String?,
  ): HttpRes {
    val conn =
      (URL(urlStr).openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = CONNECT_TIMEOUT_MS
        readTimeout = READ_TIMEOUT_MS
        useCaches = false
        for ((k, v) in headers) setRequestProperty(k, v)
        if (jsonBody != null) {
          doOutput = true
        }
      }
    return try {
      if (jsonBody != null) {
        conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
      }
      val code = conn.responseCode
      val stream = if (code in 200..399) conn.inputStream else conn.errorStream
      val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
      HttpRes(code, text)
    } finally {
      conn.disconnect()
    }
  }

  private fun fetchBytes(urlStr: String): ByteArray? =
    runCatching {
      val conn =
        (URL(urlStr).openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          instanceFollowRedirects = true
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          setRequestProperty("User-Agent", "MosqueFinder-Android")
        }
      try {
        if (conn.responseCode !in 200..299) return@runCatching null
        conn.inputStream.use { input ->
          val out = ByteArrayOutputStream()
          val buf = ByteArray(8192)
          var total = 0
          while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > MAX_DOWNLOAD_BYTES) return@runCatching null
            out.write(buf, 0, read)
          }
          out.toByteArray()
        }
      } finally {
        conn.disconnect()
      }
    }.getOrNull()
}
