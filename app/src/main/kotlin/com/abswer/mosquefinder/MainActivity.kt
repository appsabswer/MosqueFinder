package com.abswer.mosquefinder

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.data.local.DarkModePreference
import com.abswer.mosquefinder.ui.auth.AuthViewModel
import com.abswer.mosquefinder.ui.navigation.AppNavHost
import com.abswer.mosquefinder.ui.theme.SunniMasjidFinderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      val authViewModel: AuthViewModel = hiltViewModel()
      val prefs by authViewModel.userPreferences.collectAsStateWithLifecycle()
      val isDark =
        when (prefs.darkMode) {
          DarkModePreference.SYSTEM -> isSystemInDarkTheme()
          DarkModePreference.LIGHT -> false
          DarkModePreference.DARK -> true
        }

      LaunchedEffect(isDark) {
        val navStyle =
          if (isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
          }
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
          navigationBarStyle = navStyle,
        )
      }

      SunniMasjidFinderTheme(
        darkModePreference = prefs.darkMode,
        largeFontEnabled = prefs.largeFontEnabled,
        dynamicColorEnabled = prefs.dynamicColorEnabled,
      ) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          AppNavHost(authViewModel = authViewModel)
        }
      }
    }
  }
}
