package com.abswer.mosquefinder.data.repository

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.data.local.AppDatabase
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.local.entity.FavoriteEntity
import com.abswer.mosquefinder.data.remote.FirestoreMapper
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.UserProfile
import com.abswer.mosquefinder.domain.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class AuthRepository @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val firebaseAuth: FirebaseAuth,
  private val firestore: FirebaseFirestore,
  private val database: AppDatabase,
  private val prefs: UserPreferencesDataStore,
) {
  private val _roleInfo = MutableStateFlow(RoleInfo())
  val roleInfo: StateFlow<RoleInfo> = _roleInfo.asStateFlow()

  private val _userProfile = MutableStateFlow<UserProfile?>(null)
  val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

  val authState: Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      trySend(auth.currentUser)
    }
    firebaseAuth.addAuthStateListener(listener)
    trySend(firebaseAuth.currentUser)
    awaitClose { firebaseAuth.removeAuthStateListener(listener) }
  }

  fun currentUser(): FirebaseUser? = firebaseAuth.currentUser

  fun isPlaceholderGoogleServices(): Boolean {
    val webClientId = context.getString(R.string.default_web_client_id)
    return webClientId.contains("placeholderwebclientid")
  }

  suspend fun signInWithGoogle(activity: Activity): Result<FirebaseUser> =
    runCatching {
      val webClientId = context.getString(R.string.default_web_client_id)
      val idToken = requestGoogleIdToken(activity, webClientId, filterAuthorized = false)
      val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
      val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
      val user = authResult.user ?: error("ব্যবহারকারীর তথ্য পাওয়া যায়নি।")

      prefs.setTermsAccepted(true)
      bootstrapUserAndRole(user)
      user
    }

  suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> =
    runCatching {
      val cleanEmail = email.trim()
      require(cleanEmail.isNotBlank() && password.isNotBlank()) { "ইমেইল এবং পাসওয়ার্ড দিন।" }
      val authResult = firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
      val user = authResult.user ?: error("ব্যবহারকারীর তথ্য পাওয়া যায়নি।")
      prefs.setTermsAccepted(true)
      bootstrapUserAndRole(user)
      user
    }

  private suspend fun requestGoogleIdToken(
    activity: Activity,
    webClientId: String,
    filterAuthorized: Boolean,
  ): String {
    val credentialManager = CredentialManager.create(activity)
    val googleIdOption =
      GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(filterAuthorized)
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(false)
        .build()

    val primaryRequest =
      GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val result =
      try {
        credentialManager.getCredential(activity, primaryRequest)
      } catch (_: NoCredentialException) {
        val fallbackOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val fallbackRequest =
          GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        credentialManager.getCredential(activity, fallbackRequest)
      }

    val customCredential =
      result.credential as? CustomCredential
        ?: error("অবৈধ ক্রেডেনশিয়াল ধরন।")
    if (customCredential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
      error("Google ID টোকেন পাওয়া যায়নি।")
    }
    return GoogleIdTokenCredential.createFrom(customCredential.data).idToken
  }

  suspend fun refreshSessionMetadata() {
    val user = firebaseAuth.currentUser ?: run {
      _roleInfo.value = RoleInfo()
      _userProfile.value = null
      return
    }
    runCatching { bootstrapUserAndRole(user) }
  }

  suspend fun ensureUserDocument(user: FirebaseUser): DocumentSnapshot {
    val userRef = firestore.collection("users").document(user.uid)
    val existing =
      runCatching { userRef.get(Source.SERVER).await() }
        .getOrElse { userRef.get().await() }

    val cleanName = (user.displayName ?: "ব্যবহারকারী").trim().ifBlank { "ব্যবহারকারী" }.take(200)
    val cleanEmail = (user.email ?: "").trim().take(254)

    if (!existing.exists()) {
      val newDoc =
        mapOf(
          "uid" to user.uid,
          "displayName" to cleanName,
          "email" to cleanEmail,
          "isBlocked" to false,
          "termsAcceptedAt" to FieldValue.serverTimestamp(),
          "lastSubmissionAt" to null,
          "favoriteIds" to emptyList<String>(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      userRef.set(newDoc).await()
      return runCatching { userRef.get(Source.SERVER).await() }
        .getOrElse { userRef.get().await() }
    }

    val updates = mutableMapOf<String, Any?>()
    if (existing.getString("displayName") != cleanName) updates["displayName"] = cleanName
    if (existing.getString("email") != cleanEmail) updates["email"] = cleanEmail
    if (!existing.contains("favoriteIds")) updates["favoriteIds"] = emptyList<String>()
    if (!existing.contains("lastSubmissionAt")) updates["lastSubmissionAt"] = null
    if (updates.isNotEmpty()) {
      updates["updatedAt"] = FieldValue.serverTimestamp()
      runCatching { userRef.update(updates).await() }
    }
    return existing
  }

  private suspend fun bootstrapUserAndRole(user: FirebaseUser) {
    val resolvedPhotoUrl =
      user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
        ?: user.providerData.firstNotNullOfOrNull { it.photoUrl?.toString()?.takeIf { url -> url.isNotBlank() } }
          .orEmpty()
    val updatedDoc = ensureUserDocument(user)
    val profile = FirestoreMapper.userFromDoc(updatedDoc)?.copy(photoUrl = resolvedPhotoUrl)
    _userProfile.value = profile
    if (profile != null && profile.favoriteIds.isNotEmpty()) {
      val now = System.currentTimeMillis()
      profile.favoriteIds.forEach { favId ->
        database.mosqueDao().addFavorite(FavoriteEntity(mosqueId = favId, addedAtEpochMs = now))
      }
    }

    val roleRef = firestore.collection("roles").document(user.uid)
    val roleDoc =
      runCatching { roleRef.get(Source.SERVER).await() }
        .recoverCatching { roleRef.get().await() }
        .getOrNull()
    Log.d(
      "AuthRepository",
      "Role doc for uid=${user.uid}: exists=${roleDoc?.exists()}, role=${roleDoc?.getString("role")}",
    )
    _roleInfo.value =
      if (roleDoc != null && roleDoc.exists()) {
        FirestoreMapper.roleFromDoc(roleDoc)
      } else {
        RoleInfo(uid = user.uid, role = UserRole.USER)
      }
  }

  suspend fun signOut() {
    runCatching {
      CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
    firebaseAuth.signOut()
    database.mosqueDao().clearFavorites()
    _roleInfo.value = RoleInfo()
    _userProfile.value = null
    prefs.clearOnSignOut()
  }

  suspend fun deleteAccount(activity: Activity): Result<Unit> =
    runCatching {
      val user = firebaseAuth.currentUser ?: error("সাইন-ইন করা নেই।")
      val usesGoogle = user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
      if (usesGoogle) {
        val webClientId = context.getString(R.string.default_web_client_id)
        val idToken = requestGoogleIdToken(activity, webClientId, filterAuthorized = true)
        user.reauthenticate(GoogleAuthProvider.getCredential(idToken, null)).await()
      }

      // Delete user profile document first while still authenticated
      firestore.collection("users").document(user.uid).delete().await()
      try {
        user.delete().await()
      } catch (e: FirebaseAuthRecentLoginRequiredException) {
        error("নিরাপত্তার জন্য অনুগ্রহ করে সাইন-আউট করে পুনরায় সাইন-ইন করে অ্যাকাউন্ট মুছুন।")
      }
      database.mosqueDao().clearFavorites()
      prefs.clearOnSignOut()
      _roleInfo.value = RoleInfo()
      _userProfile.value = null
    }
}
