package com.abswer.mosquefinder.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MediaHostConfig(
  val githubOwner: String = DEFAULT_GITHUB_OWNER,
  val githubRepo: String = DEFAULT_GITHUB_REPO,
  val githubBranch: String = DEFAULT_GITHUB_BRANCH,
  val githubToken: String = "",
  val useJsDelivrCdn: Boolean = true,
  val gitlabBaseUrl: String = DEFAULT_GITLAB_BASE_URL,
  val gitlabProject: String = "",
  val gitlabBranch: String = DEFAULT_GITHUB_BRANCH,
  val gitlabToken: String = "",
) {
  val isGitHubConfigured: Boolean
    get() =
      githubOwner.isNotBlank() &&
        githubRepo.isNotBlank() &&
        githubBranch.isNotBlank() &&
        githubToken.isNotBlank()

  val isGitLabConfigured: Boolean
    get() =
      gitlabBaseUrl.isNotBlank() &&
        gitlabProject.isNotBlank() &&
        gitlabBranch.isNotBlank() &&
        gitlabToken.isNotBlank()

  companion object {
    const val DEFAULT_GITHUB_OWNER = "appsabswer"
    const val DEFAULT_GITHUB_REPO = "MosqueFinder"
    const val DEFAULT_GITHUB_BRANCH = "main"
    const val DEFAULT_GITLAB_BASE_URL = "https://gitlab.com"
  }
}

/**
 * Stores Admin/Moderator GitHub and optional GitLab media-hosting credentials strictly on the
 * admin's local device, encrypting tokens with an AndroidKeyStore AES-GCM key.
 */
@Singleton
class AdminMediaHostStore @Inject constructor(
  @param:ApplicationContext private val appContext: Context,
) {
  companion object {
    private const val PREFS_NAME = "admin_media_host_prefs"
    private const val KEY_ALIAS = "mosquefinder_media_host_aes_v1"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128

    private const val FIELD_GH_OWNER = "gh_owner"
    private const val FIELD_GH_REPO = "gh_repo"
    private const val FIELD_GH_BRANCH = "gh_branch"
    private const val FIELD_GH_TOKEN_ENC = "gh_token_enc"
    private const val FIELD_USE_JSDELIVR = "use_jsdelivr"
    private const val FIELD_GL_BASE = "gl_base"
    private const val FIELD_GL_PROJECT = "gl_project"
    private const val FIELD_GL_BRANCH = "gl_branch"
    private const val FIELD_GL_TOKEN_ENC = "gl_token_enc"

    fun buildGitLabMirrorWorkflowYaml(
      gitlabProjectPath: String = "${MediaHostConfig.DEFAULT_GITHUB_OWNER}/${MediaHostConfig.DEFAULT_GITHUB_REPO}",
      branch: String = MediaHostConfig.DEFAULT_GITHUB_BRANCH,
    ): String {
      val cleanProj =
        gitlabProjectPath
          .trim()
          .ifBlank { "${MediaHostConfig.DEFAULT_GITHUB_OWNER}/${MediaHostConfig.DEFAULT_GITHUB_REPO}" }
      val cleanBranch = branch.trim().ifBlank { MediaHostConfig.DEFAULT_GITHUB_BRANCH }
      return """
        |name: Mirror Mosque Photos to GitLab
        |on:
        |  push:
        |    branches: [ $cleanBranch ]
        |jobs:
        |  mirror:
        |    runs-on: ubuntu-latest
        |    steps:
        |      - uses: actions/checkout@v4
        |        with:
        |          fetch-depth: 0
        |      - name: Push to GitLab mirror
        |        env:
        |          GITLAB_TOKEN: ${'$'}{{ secrets.GITLAB_MIRROR_TOKEN }}
        |        run: |
        |          git push --force https://oauth2:${'$'}{GITLAB_TOKEN}@gitlab.com/$cleanProj.git HEAD:refs/heads/$cleanBranch
      """.trimMargin()
    }
  }

  private val prefs by lazy { appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
  private val loadLock = Any()
  @Volatile private var loaded = false
  private val _config = MutableStateFlow(MediaHostConfig())
  val config: StateFlow<MediaHostConfig> = _config.asStateFlow()

  fun preload() {
    if (loaded) return
    synchronized(loadLock) {
      if (loaded) return
      _config.value = loadFromPrefs()
      loaded = true
    }
  }

  fun currentConfig(): MediaHostConfig {
    preload()
    return _config.value
  }

  fun save(newConfig: MediaHostConfig) {
    val normalized =
      newConfig.copy(
        githubOwner = newConfig.githubOwner.trim().ifBlank { MediaHostConfig.DEFAULT_GITHUB_OWNER },
        githubRepo = newConfig.githubRepo.trim().ifBlank { MediaHostConfig.DEFAULT_GITHUB_REPO },
        githubBranch = newConfig.githubBranch.trim().ifBlank { MediaHostConfig.DEFAULT_GITHUB_BRANCH },
        githubToken = newConfig.githubToken.trim(),
        gitlabBaseUrl = newConfig.gitlabBaseUrl.trim().trimEnd('/').ifBlank { MediaHostConfig.DEFAULT_GITLAB_BASE_URL },
        gitlabProject = newConfig.gitlabProject.trim().trim('/'),
        gitlabBranch = newConfig.gitlabBranch.trim().ifBlank { MediaHostConfig.DEFAULT_GITHUB_BRANCH },
        gitlabToken = newConfig.gitlabToken.trim(),
      )
    prefs
      .edit()
      .putString(FIELD_GH_OWNER, normalized.githubOwner)
      .putString(FIELD_GH_REPO, normalized.githubRepo)
      .putString(FIELD_GH_BRANCH, normalized.githubBranch)
      .putString(FIELD_GH_TOKEN_ENC, encryptToken(normalized.githubToken))
      .putBoolean(FIELD_USE_JSDELIVR, normalized.useJsDelivrCdn)
      .putString(FIELD_GL_BASE, normalized.gitlabBaseUrl)
      .putString(FIELD_GL_PROJECT, normalized.gitlabProject)
      .putString(FIELD_GL_BRANCH, normalized.gitlabBranch)
      .putString(FIELD_GL_TOKEN_ENC, encryptToken(normalized.gitlabToken))
      .apply()
    _config.value = normalized
  }

  fun clear() {
    prefs.edit().clear().apply()
    _config.value = MediaHostConfig()
  }

  private fun loadFromPrefs(): MediaHostConfig =
    MediaHostConfig(
      githubOwner =
        prefs.getString(FIELD_GH_OWNER, MediaHostConfig.DEFAULT_GITHUB_OWNER)
          .orEmpty()
          .ifBlank { MediaHostConfig.DEFAULT_GITHUB_OWNER },
      githubRepo =
        prefs.getString(FIELD_GH_REPO, MediaHostConfig.DEFAULT_GITHUB_REPO)
          .orEmpty()
          .ifBlank { MediaHostConfig.DEFAULT_GITHUB_REPO },
      githubBranch =
        prefs.getString(FIELD_GH_BRANCH, MediaHostConfig.DEFAULT_GITHUB_BRANCH)
          .orEmpty()
          .ifBlank { MediaHostConfig.DEFAULT_GITHUB_BRANCH },
      githubToken = decryptToken(prefs.getString(FIELD_GH_TOKEN_ENC, "").orEmpty()),
      useJsDelivrCdn = prefs.getBoolean(FIELD_USE_JSDELIVR, true),
      gitlabBaseUrl =
        prefs.getString(FIELD_GL_BASE, MediaHostConfig.DEFAULT_GITLAB_BASE_URL)
          .orEmpty()
          .ifBlank { MediaHostConfig.DEFAULT_GITLAB_BASE_URL },
      gitlabProject = prefs.getString(FIELD_GL_PROJECT, "").orEmpty(),
      gitlabBranch =
        prefs.getString(FIELD_GL_BRANCH, MediaHostConfig.DEFAULT_GITHUB_BRANCH)
          .orEmpty()
          .ifBlank { MediaHostConfig.DEFAULT_GITHUB_BRANCH },
      gitlabToken = decryptToken(prefs.getString(FIELD_GL_TOKEN_ENC, "").orEmpty()),
    )

  private fun getOrCreateAesKey(): SecretKey {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    val existing = (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
    if (existing != null) return existing

    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val spec =
      KeyGenParameterSpec.Builder(
        KEY_ALIAS,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .build()
    generator.init(spec)
    return generator.generateKey()
  }

  private fun encryptToken(plainText: String): String {
    if (plainText.isBlank()) return ""
    return runCatching {
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
      val iv = cipher.iv
      val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
      val packed = ByteBuffer.allocate(4 + iv.size + encrypted.size)
      packed.putInt(iv.size)
      packed.put(iv)
      packed.put(encrypted)
      Base64.encodeToString(packed.array(), Base64.NO_WRAP)
    }.getOrDefault("")
  }

  private fun decryptToken(cipherText: String): String {
    if (cipherText.isBlank()) return ""
    return runCatching {
      val raw = Base64.decode(cipherText, Base64.NO_WRAP)
      val buf = ByteBuffer.wrap(raw)
      val ivLen = buf.int
      if (ivLen !in 12..32 || ivLen > buf.remaining()) return ""
      val iv = ByteArray(ivLen)
      buf.get(iv)
      val encrypted = ByteArray(buf.remaining())
      buf.get(encrypted)
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
      String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrDefault("")
  }
}
