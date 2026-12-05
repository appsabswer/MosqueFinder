package com.abswer.mosquefinder.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.add.AddMosqueScreen
import com.abswer.mosquefinder.ui.add.AddMosqueViewModel
import com.abswer.mosquefinder.ui.admin.AdminPanelScreen
import com.abswer.mosquefinder.ui.admin.AdminReviewScreen
import com.abswer.mosquefinder.ui.admin.AdminViewModel
import com.abswer.mosquefinder.ui.auth.AuthViewModel
import com.abswer.mosquefinder.ui.auth.LocationPermissionScreen
import com.abswer.mosquefinder.ui.auth.SignInScreen
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.detail.MosqueDetailScreen
import com.abswer.mosquefinder.ui.detail.MosqueDetailViewModel
import com.abswer.mosquefinder.ui.favorites.FavoritesScreen
import com.abswer.mosquefinder.ui.favorites.FavoritesViewModel
import com.abswer.mosquefinder.ui.map.MapScreen
import com.abswer.mosquefinder.ui.map.MapViewModel
import com.abswer.mosquefinder.ui.nearby.NearbyScreen
import com.abswer.mosquefinder.ui.nearby.NearbyViewModel
import com.abswer.mosquefinder.ui.profile.MySubmissionsScreen
import com.abswer.mosquefinder.ui.profile.ProfileScreen
import com.abswer.mosquefinder.ui.profile.ProfileViewModel
import com.abswer.mosquefinder.ui.search.BrowseSearchScreen
import com.abswer.mosquefinder.ui.search.BrowseSearchViewModel
import com.abswer.mosquefinder.ui.theme.MasjidTheme

private data class BottomTab(
  val route: String,
  val labelRes: Int,
  val icon: ImageVector,
  val isCenterAction: Boolean = false,
)

private val bottomTabs =
  listOf(
    BottomTab(Routes.TAB_NEARBY, R.string.nav_nearby, Icons.Rounded.Home),
    BottomTab(Routes.TAB_MAP, R.string.nav_map, Icons.Default.Map),
    BottomTab(Routes.TAB_ADD, R.string.nav_add, Icons.Default.Add, isCenterAction = true),
    BottomTab(Routes.TAB_FAVORITES, R.string.nav_favorites, Icons.Default.Favorite),
    BottomTab(Routes.TAB_PROFILE, R.string.nav_profile, Icons.Default.Person),
  )

@Composable
fun AppNavHost(authViewModel: AuthViewModel) {
  val navController = rememberNavController()
  val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
  val prefs by authViewModel.userPreferences.collectAsStateWithLifecycle()
  val isPrefsLoaded by authViewModel.isPrefsLoaded.collectAsStateWithLifecycle()

  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  if (!isPrefsLoaded) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    return
  }

  val startDestination =
    when {
      currentUser == null -> Routes.SIGN_IN
      !prefs.locationIntroCompleted -> Routes.LOCATION_PERMISSION
      else -> Routes.TAB_NEARBY
    }

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val showBottomBar = bottomTabs.any { tab ->
    currentDestination?.hierarchy?.any { it.route == tab.route } == true
  }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  Scaffold(
    contentWindowInsets =
      ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
    bottomBar = {
      if (showBottomBar) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = dimens.navDockMarginH, vertical = dimens.navDockMarginB)
              .height(dimens.navDockHeightTotal),
        ) {
          Surface(
            shape = shapes.navDock,
            color = colors.navDockBg,
            border = BorderStroke(dimens.hairline, colors.navDockBorder),
            shadowElevation = dimens.elevationHigh,
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(dimens.navBarHeight),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = dimens.spaceSm),
              horizontalArrangement = Arrangement.SpaceAround,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              bottomTabs.forEach { tab ->
                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                val iconScale by animateFloatAsState(
                  targetValue = if (selected) motion.activeTabScale else 1f,
                  animationSpec = motion.floatSpringBouncy(),
                  label = "tab_scale_${tab.route}",
                )
                val pillColor by animateColorAsState(
                  targetValue =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else colors.transparent,
                  animationSpec = motion.tweenFast(),
                  label = "tab_bg_${tab.route}",
                )
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(shapes.input)
                      .clickable { navigateTab(tab.route) }
                      .padding(vertical = dimens.spaceXs),
                ) {
                  if (tab.isCenterAction) {
                    Spacer(modifier = Modifier.height(dimens.navIconSlotHeight))
                  } else {
                    Box(
                      modifier =
                        Modifier
                          .height(dimens.navIconSlotHeight)
                          .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                          },
                      contentAlignment = Alignment.Center,
                    ) {
                      Box(
                        modifier =
                          Modifier
                            .clip(shapes.pill)
                            .background(pillColor)
                            .padding(horizontal = dimens.navPillPadH, vertical = dimens.navPillPadV),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = tab.icon,
                          contentDescription = stringResource(tab.labelRes),
                          tint =
                            if (selected) {
                              MaterialTheme.colorScheme.primary
                            } else {
                              MaterialTheme.colorScheme.onSurfaceVariant
                            },
                          modifier = Modifier.size(dimens.iconLg),
                        )
                      }
                    }
                  }
                  Text(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected || tab.isCenterAction) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    color =
                      when {
                        selected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                      },
                  )
                  val dotAlpha by animateFloatAsState(
                    targetValue = if (selected && !tab.isCenterAction) 1f else 0f,
                    animationSpec = motion.tweenFast(),
                    label = "tab_dot_${tab.route}",
                  )
                  // Reserve fixed indicator slot so all 5 bottom tab labels stay on the same baseline
                  Box(
                    modifier =
                      Modifier
                        .padding(top = dimens.space2xs)
                        .size(width = dimens.activeDotWidth, height = dimens.activeDotHeight)
                        .graphicsLayer { alpha = dotAlpha }
                        .clip(shapes.pill)
                        .background(colors.goldAccent),
                  )
                }
              }
            }
          }

          val addSelected = currentDestination?.hierarchy?.any { it.route == Routes.TAB_ADD } == true
          val addScale by animateFloatAsState(
            targetValue = if (addSelected) motion.activeTabScale else 1f,
            animationSpec = motion.floatSpringBouncy(),
            label = "center_add_scale",
          )
          Box(
            modifier =
              Modifier
                .align(Alignment.TopCenter)
                .size(dimens.navCenterOrb)
                .graphicsLayer {
                  scaleX = addScale
                  scaleY = addScale
                }
                .shadow(elevation = dimens.elevationFloating, shape = shapes.circle, clip = false)
                .clip(shapes.circle)
                .background(
                  Brush.verticalGradient(listOf(colors.navCenterOrbStart, colors.navCenterOrbEnd)),
                )
                .border(dimens.stroke, colors.navCenterOrbRim, shapes.circle)
                .clickable { navigateTab(Routes.TAB_ADD) },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = stringResource(R.string.nav_add),
              tint = colors.onNavCenterOrb,
              modifier = Modifier.size(dimens.navOrbIcon),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = startDestination,
      enterTransition = { motion.screenEnter() },
      exitTransition = { motion.screenExit() },
      popEnterTransition = { motion.screenPopEnter() },
      popExitTransition = { motion.screenPopExit() },
      modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
    ) {
      composable(Routes.SIGN_IN) {
        SignInScreen(
          viewModel = authViewModel,
          onSignedIn = {
            navController.navigate(Routes.LOCATION_PERMISSION) {
              popUpTo(Routes.SIGN_IN) { inclusive = true }
            }
          },
        )
      }

      composable(Routes.LOCATION_PERMISSION) {
        LocationPermissionScreen(
          viewModel = authViewModel,
          onComplete = {
            navController.navigate(Routes.TAB_NEARBY) {
              popUpTo(Routes.LOCATION_PERMISSION) { inclusive = true }
            }
          },
        )
      }

      composable(Routes.TAB_NEARBY) {
        val vm: NearbyViewModel = hiltViewModel()
        NearbyScreen(
          viewModel = vm,
          onOpenMosqueDetail = { id -> navController.navigate(Routes.mosqueDetail(id)) },
          onOpenBrowseSearch = { navController.navigate(Routes.BROWSE_SEARCH) },
          onOpenAddMosque = { navigateTab(Routes.TAB_ADD) },
          onOpenMap = { navigateTab(Routes.TAB_MAP) },
          onOpenFavorites = { navigateTab(Routes.TAB_FAVORITES) },
          onOpenProfile = { navigateTab(Routes.TAB_PROFILE) },
        )
      }

      composable(Routes.TAB_MAP) {
        val vm: MapViewModel = hiltViewModel()
        MapScreen(
          viewModel = vm,
          onOpenMosqueDetail = { id -> navController.navigate(Routes.mosqueDetail(id)) },
        )
      }

      composable(Routes.TAB_ADD) {
        val vm: AddMosqueViewModel = hiltViewModel()
        AddMosqueScreen(
          viewModel = vm,
          onDoneNavigateToSubmissions = { navController.navigate(Routes.MY_SUBMISSIONS) },
        )
      }

      composable(
        route = Routes.EDIT_SUBMISSION,
        arguments = listOf(navArgument("submissionId") { type = NavType.StringType }),
      ) {
        val vm: AddMosqueViewModel = hiltViewModel()
        AddMosqueScreen(
          viewModel = vm,
          onDoneNavigateToSubmissions = { navController.popBackStack() },
          onBack = { navController.popBackStack() },
        )
      }

      composable(
        route = Routes.EDIT_MOSQUE,
        arguments = listOf(navArgument("mosqueId") { type = NavType.StringType }),
      ) {
        val vm: AddMosqueViewModel = hiltViewModel()
        AddMosqueScreen(
          viewModel = vm,
          onDoneNavigateToSubmissions = {
            navController.navigate(Routes.MY_SUBMISSIONS) {
              popUpTo(Routes.EDIT_MOSQUE) { inclusive = true }
            }
          },
          onDoneDirectEdit = {
            navController.previousBackStackEntry?.savedStateHandle?.set("mosque_updated", true)
            navController.popBackStack()
          },
          onBack = { navController.popBackStack() },
        )
      }

      composable(Routes.TAB_FAVORITES) {
        val vm: FavoritesViewModel = hiltViewModel()
        FavoritesScreen(
          viewModel = vm,
          onOpenMosqueDetail = { id -> navController.navigate(Routes.mosqueDetail(id)) },
          onExploreNearby = { navigateTab(Routes.TAB_NEARBY) },
        )
      }

      composable(Routes.TAB_PROFILE) {
        val vm: ProfileViewModel = hiltViewModel()
        ProfileScreen(
          viewModel = vm,
          onOpenMySubmissions = { navController.navigate(Routes.MY_SUBMISSIONS) },
          onOpenAdminPanel = { navController.navigate(Routes.ADMIN_PANEL) },
          onSignedOut = {
            navController.navigate(Routes.SIGN_IN) {
              popUpTo(0) { inclusive = true }
            }
          },
        )
      }

      composable(Routes.BROWSE_SEARCH) {
        val vm: BrowseSearchViewModel = hiltViewModel()
        BrowseSearchScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
          onOpenMosqueDetail = { id -> navController.navigate(Routes.mosqueDetail(id)) },
        )
      }

      composable(
        route = Routes.MOSQUE_DETAIL,
        arguments = listOf(navArgument("mosqueId") { type = NavType.StringType }),
      ) { backStackEntry ->
        val vm: MosqueDetailViewModel = hiltViewModel()
        val wasUpdated by backStackEntry.savedStateHandle
          .getStateFlow("mosque_updated", false)
          .collectAsStateWithLifecycle()
        MosqueDetailScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
          onEditMosque = { id -> navController.navigate(Routes.editMosque(id)) },
          wasUpdated = wasUpdated,
          onConsumeUpdated = { backStackEntry.savedStateHandle["mosque_updated"] = false },
        )
      }

      composable(Routes.MY_SUBMISSIONS) {
        val vm: ProfileViewModel = hiltViewModel()
        MySubmissionsScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
          onEditSubmission = { subId -> navController.navigate(Routes.editSubmission(subId)) },
        )
      }

      composable(Routes.ADMIN_PANEL) {
        val vm: AdminViewModel = hiltViewModel()
        AdminPanelScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
          onOpenReview = { subId -> navController.navigate(Routes.adminReview(subId)) },
          onOpenMosqueDetail = { mosqueId -> navController.navigate(Routes.mosqueDetail(mosqueId)) },
          onOpenBrowseSearch = { navController.navigate(Routes.BROWSE_SEARCH) },
        )
      }

      composable(
        route = Routes.ADMIN_REVIEW,
        arguments = listOf(navArgument("submissionId") { type = NavType.StringType }),
      ) { backStack ->
        val subId = backStack.arguments?.getString("submissionId")?.takeIf { it.isNotBlank() }
          ?: return@composable
        val parentEntry = runCatching { navController.getBackStackEntry(Routes.ADMIN_PANEL) }.getOrNull()
        val vm: AdminViewModel = if (parentEntry != null) hiltViewModel(parentEntry) else hiltViewModel()
        AdminReviewScreen(
          submissionId = subId,
          viewModel = vm,
          onBack = { navController.popBackStack() },
        )
      }
    }
  }
}
