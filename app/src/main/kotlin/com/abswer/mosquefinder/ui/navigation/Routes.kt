package com.abswer.mosquefinder.ui.navigation

object Routes {
  const val SIGN_IN = "sign_in"
  const val LOCATION_PERMISSION = "location_permission"

  // Bottom bar tabs
  const val TAB_NEARBY = "tab_nearby"
  const val TAB_MAP = "tab_map"
  const val TAB_ADD = "tab_add"
  const val TAB_FAVORITES = "tab_favorites"
  const val TAB_PROFILE = "tab_profile"

  // Secondary routes
  const val BROWSE_SEARCH = "browse_search"
  const val MOSQUE_DETAIL = "mosque_detail/{mosqueId}"
  const val EDIT_SUBMISSION = "edit_submission/{submissionId}"
  const val EDIT_MOSQUE = "edit_mosque/{mosqueId}"
  const val MY_SUBMISSIONS = "my_submissions"
  const val ADMIN_PANEL = "admin_panel"
  const val ADMIN_REVIEW = "admin_review/{submissionId}"

  fun mosqueDetail(mosqueId: String): String = "mosque_detail/$mosqueId"
  fun editSubmission(submissionId: String): String = "edit_submission/$submissionId"
  fun editMosque(mosqueId: String): String = "edit_mosque/$mosqueId"
  fun adminReview(submissionId: String): String = "admin_review/$submissionId"
}
