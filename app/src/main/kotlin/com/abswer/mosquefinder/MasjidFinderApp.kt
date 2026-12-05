package com.abswer.mosquefinder

import android.app.Application
import com.abswer.mosquefinder.data.local.AdminMediaHostStore
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.google.firebase.Firebase
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.initialize
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class MasjidFinderApp : Application() {
  @Inject lateinit var bdLocationProvider: BdLocationProvider
  @Inject lateinit var adminMediaHostStore: AdminMediaHostStore

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    Firebase.initialize(this)
    if (BuildConfig.DEBUG) {
      FirebaseFirestore.setLoggingEnabled(true)
      runCatching {
        val factory =
          Class
            .forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
            .getMethod("getInstance")
            .invoke(null) as? AppCheckProviderFactory
        if (factory != null) {
          Firebase.appCheck.installAppCheckProviderFactory(factory)
        }
      }
    } else {
      Firebase.appCheck.installAppCheckProviderFactory(
        PlayIntegrityAppCheckProviderFactory.getInstance(),
      )
    }
    // Pre-warm district JSON and encrypted media prefs off the main thread before UI frame 1
    appScope.launch {
      runCatching { bdLocationProvider.preload() }
      runCatching { adminMediaHostStore.preload() }
    }
  }
}
