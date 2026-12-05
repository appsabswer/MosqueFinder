package com.abswer.mosquefinder.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class ExternalPhotoHostUrlsTest {
  @Test
  fun parseGitHubOwnerAndRepo_handlesSlashCombinedOrSeparateInputs() {
    assertEquals("abswer" to "mosque-photos", ExternalPhotoHostUrls.parseGitHubOwnerAndRepo("abswer", "mosque-photos"))
    assertEquals("abswer" to "mosque-photos", ExternalPhotoHostUrls.parseGitHubOwnerAndRepo("", "abswer/mosque-photos"))
    assertEquals("abswer" to "mosque-photos", ExternalPhotoHostUrls.parseGitHubOwnerAndRepo("https://github.com/abswer/mosque-photos", ""))
  }

  @Test
  fun buildCdnAndMirrorUrls_formatsImmutableGitHubAndGitLabLinks() {
    val path = ExternalPhotoHostUrls.photoRepoPath("mosque_123")
    assertEquals("photos/mosque_123.webp", path)

    val cdn = ExternalPhotoHostUrls.buildJsDelivrUrl("abswer", "mosque-photos", "abc1234", path)
    assertEquals("https://cdn.jsdelivr.net/gh/abswer/mosque-photos@abc1234/photos/mosque_123.webp", cdn)

    val rawGl =
      ExternalPhotoHostUrls.buildGitLabRawUrl(
        baseUrl = "https://gitlab.com/",
        projectPathWithNamespace = "/abswer/mosque-photos/",
        ref = "main",
        path = path,
      )
    assertEquals("https://gitlab.com/abswer/mosque-photos/-/raw/main/photos/mosque_123.webp", rawGl)
  }

  @Test
  fun fallbackUrlsForDownload_includesMirrorAndDerivedRawGitHub() {
    val cdn = "https://cdn.jsdelivr.net/gh/abswer/mosque-photos@abc1234/photos/m1.webp"
    val gl = "https://gitlab.com/abswer/mosque-photos/-/raw/main/photos/m1.webp"
    val urls = ExternalPhotoHostUrls.fallbackUrlsForDownload(cdn, gl)
    assertEquals(
      listOf(
        cdn,
        gl,
        "https://raw.githubusercontent.com/abswer/mosque-photos/abc1234/photos/m1.webp",
      ),
      urls,
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun validateMosqueId_rejectsPathTraversalCharacters() {
    ExternalPhotoHostUrls.validateMosqueId("../secret")
  }
}
