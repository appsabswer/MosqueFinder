package com.abswer.mosquefinder.ui.auth

import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.components.GoldOrnamentDivider
import com.abswer.mosquefinder.ui.components.HeroAmbientGlowOverlay
import com.abswer.mosquefinder.ui.components.IslamicGeometricOverlay
import com.abswer.mosquefinder.ui.components.LegalInfoBottomSheet
import com.abswer.mosquefinder.ui.components.LegalInfoTopic
import com.abswer.mosquefinder.ui.components.MosqueEmblemCanvas
import com.abswer.mosquefinder.ui.components.PillSelectorField
import com.abswer.mosquefinder.ui.components.VisualButtonTone
import com.abswer.mosquefinder.ui.components.VisualPrimaryActionButton
import com.abswer.mosquefinder.ui.components.VisualTonalActionButton
import com.abswer.mosquefinder.ui.components.animatedAuroraBackground
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.openExternalUrl
import com.abswer.mosquefinder.ui.theme.MasjidTheme

private data class OnboardingSlide(
  val icon: ImageVector,
  val title: String,
  val subtitle: String,
)

@Composable
fun SignInScreen(
  viewModel: AuthViewModel,
  onSignedIn: () -> Unit,
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var activeLegalTopic by rememberSaveable { mutableStateOf<LegalInfoTopic?>(null) }
  var showEmailDialog by rememberSaveable { mutableStateOf(false) }
  val slides =
    remember {
      listOf(
        OnboardingSlide(
          icon = Icons.Default.VerifiedUser,
          title = "আহলে সুন্নাত যাচাইকৃত মসজিদ",
          subtitle = "মিলাদ-ক্বিয়াম, সালাতু সালাম ও খতিব পরিচয়সহ বিশ্বস্ত ডিরেক্টরি।",
        ),
        OnboardingSlide(
          icon = Icons.Default.Schedule,
          title = "জামাতের সময় ও সুবিধাদি",
          subtitle = "পাঁচ ওয়াক্ত ও জুমার সময়, অজুখানা, পার্কিং ও মহিলাদের নামাজের তথ্য।",
        ),
        OnboardingSlide(
          icon = Icons.Default.Directions,
          title = "অফলাইন প্যাক ও ম্যাপ নির্দেশনা",
          subtitle = "নিজ জেলার সম্পূর্ণ তালিকা অফলাইনে রাখুন এবং এক ট্যাপে পথ দেখুন।",
        ),
      )
    }
  val pagerState = rememberPagerState(pageCount = { slides.size })
  val haloTransition = rememberInfiniteTransition(label = "emblem_halo")
  val haloScale by haloTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationPulseMs),
        repeatMode = RepeatMode.Reverse,
      ),
    label = "halo_scale",
  )

  Scaffold { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding())
          .verticalScroll(rememberScrollState()),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(shapes.heroBottom)
            .animatedAuroraBackground(),
      ) {
        IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
        HeroAmbientGlowOverlay(modifier = Modifier.matchParentSize())

        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = dimens.space2xl, vertical = dimens.space2xl),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
        ) {
          Box(
            modifier =
              Modifier
                .size(dimens.emblemHero)
                .graphicsLayer {
                  scaleX = haloScale
                  scaleY = haloScale
                }
                .clip(shapes.circle)
                .background(colors.onHeroSurface)
                .border(dimens.stroke, colors.goldAccent.copy(alpha = 0.85f), shapes.circle),
            contentAlignment = Alignment.Center,
          ) {
            MosqueEmblemCanvas(modifier = Modifier.size(dimens.emblemBoxLg))
          }
          Spacer(modifier = Modifier.height(dimens.spaceXs))
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onHero,
            textAlign = TextAlign.Center,
          )
          Text(
            text = stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onHeroMuted,
            textAlign = TextAlign.Center,
          )
        }
      }

      Column(
        modifier = Modifier.padding(dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
      ) {
        Card(
          shape = shapes.cardLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = cardBorderStroke(),
          elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationCard),
        ) {
          Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
          ) {
            Text(
              text = stringResource(R.string.signin_title),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            GoldOrnamentDivider()

            HorizontalPager(
              state = pagerState,
              modifier = Modifier.fillMaxWidth(),
            ) { page ->
              val slide = slides[page]
              FeatureBullet(
                icon = slide.icon,
                title = slide.title,
                subtitle = slide.subtitle,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              repeat(slides.size) { index ->
                val isCurrent = pagerState.currentPage == index
                val pillWidth by animateDpAsState(
                  targetValue = if (isCurrent) dimens.space3xl else dimens.spaceMd,
                  animationSpec = motion.dpSpringBouncy(),
                  label = "dot_w_$index",
                )
                val pillColor by animateColorAsState(
                  targetValue =
                    if (isCurrent) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                  animationSpec = motion.tweenFast(),
                  label = "dot_c_$index",
                )
                Box(
                  modifier =
                    Modifier
                      .padding(horizontal = dimens.spaceXs)
                      .height(dimens.spaceMd)
                      .width(pillWidth)
                      .clip(shapes.pill)
                      .background(pillColor),
                )
              }
            }
          }
        }

        if (viewModel.isPlaceholderConfig) {
          Card(
            shape = shapes.cardCompact,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          ) {
            Row(
              modifier = Modifier.padding(dimens.cardPaddingCompact),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
              )
              Spacer(modifier = Modifier.width(dimens.spaceMd))
              Text(
                text = stringResource(R.string.signin_placeholder_warning),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
            }
          }
        }

        Surface(
          shape = shapes.cardElevated,
          color = MaterialTheme.colorScheme.surface,
          border = cardBorderStroke(),
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(shapes.cardElevated)
              .clickable { viewModel.setTermsChecked(!uiState.termsChecked) },
        ) {
          Column(
            modifier =
              Modifier.padding(
                horizontal = dimens.spaceLg,
                vertical = dimens.spaceLg - dimens.space2xs,
              ),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Checkbox(
                checked = uiState.termsChecked,
                onCheckedChange = { viewModel.setTermsChecked(it) },
              )
              Text(
                text = stringResource(R.string.signin_terms_checkbox),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              val privacyUrl = stringResource(R.string.url_privacy_policy)
              TextButton(onClick = { activeLegalTopic = LegalInfoTopic.TERMS_OF_SERVICE }) {
                Text(stringResource(R.string.signin_read_terms))
              }
              TextButton(onClick = { openExternalUrl(context, privacyUrl) }) {
                Text(stringResource(R.string.signin_read_privacy))
              }
            }
          }
        }

        AnimatedVisibility(visible = uiState.errorMessage != null) {
          uiState.errorMessage?.let { error ->
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = shapes.button,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = error,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(dimens.spaceLg),
              )
            }
          }
        }

        if (uiState.isSigningIn) {
          VisualPrimaryActionButton(
            label = "সাইন-ইন যাচাই হচ্ছে…",
            icon = Icons.Default.VerifiedUser,
            tone = VisualButtonTone.GOLD,
            showChevron = false,
            enabled = false,
            onClick = {},
          )
        } else {
          VisualPrimaryActionButton(
            label = stringResource(R.string.signin_google_button),
            subtitle = "নিরাপদ Google অ্যাকাউন্ট দিয়ে যুক্ত হোন",
            icon = Icons.Default.VerifiedUser,
            tone = VisualButtonTone.GOLD,
            onClick = {
              val activity = context as? Activity ?: return@VisualPrimaryActionButton
              viewModel.signInWithGoogle(activity, onSignedIn)
            },
          )
          TextButton(
            onClick = { showEmailDialog = true },
            modifier = Modifier.align(Alignment.CenterHorizontally),
          ) {
            Icon(
              imageVector = Icons.Default.Email,
              contentDescription = null,
              modifier = Modifier.size(dimens.iconSm),
            )
            Spacer(modifier = Modifier.width(dimens.spaceXs))
            Text(stringResource(R.string.signin_email_button))
          }
        }
      }
    }

    if (showEmailDialog) {
      EmailSignInDialog(
        termsChecked = uiState.termsChecked,
        onTermsCheckedChange = viewModel::setTermsChecked,
        onDismiss = { showEmailDialog = false },
        onSubmit = { email, password ->
          showEmailDialog = false
          viewModel.signInWithEmail(email, password, onSignedIn)
        },
      )
    }

    activeLegalTopic?.let { topic ->
      LegalInfoBottomSheet(
        topic = topic,
        onDismiss = { activeLegalTopic = null },
      )
    }
  }
}

@Composable
private fun EmailSignInDialog(
  termsChecked: Boolean,
  onTermsCheckedChange: (Boolean) -> Unit,
  onDismiss: () -> Unit,
  onSubmit: (String, String) -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var passwordVisible by rememberSaveable { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.signin_email_dialog_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text(stringResource(R.string.signin_email_hint)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(stringResource(R.string.signin_password_hint)) },
          singleLine = true,
          visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
              Icon(
                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = null,
              )
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth().clickable { onTermsCheckedChange(!termsChecked) },
        ) {
          Checkbox(
            checked = termsChecked,
            onCheckedChange = onTermsCheckedChange,
          )
          Text(
            text = stringResource(R.string.signin_terms_checkbox),
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(email, password) },
        enabled = email.isNotBlank() && password.isNotBlank() && termsChecked,
        shape = shapes.button,
      ) {
        Text(stringResource(R.string.signin_email_submit))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.btn_cancel))
      }
    },
  )
}

@Composable
private fun FeatureBullet(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier
          .size(dimens.emblemBox)
          .clip(shapes.chip)
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(dimens.iconLg),
      )
    }
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPermissionScreen(
  viewModel: AuthViewModel,
  onComplete: () -> Unit,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val districts = remember { viewModel.allDistricts() }
  var selectedDistrictCode by rememberSaveable { mutableStateOf("BD-13") }
  val selectedDistrict = remember(selectedDistrictCode) {
    districts.firstOrNull { it.code == selectedDistrictCode } ?: districts.first()
  }
  var showDistrictSheet by rememberSaveable { mutableStateOf(false) }
  var permissionDenied by rememberSaveable { mutableStateOf(false) }

  val launcher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { perms ->
      val granted =
        perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        viewModel.onLocationPermissionGranted(onComplete)
      } else {
        permissionDenied = true
      }
    }

  Scaffold { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding())
          .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(shapes.heroBottom)
            .animatedAuroraBackground(),
      ) {
        IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
        HeroAmbientGlowOverlay(modifier = Modifier.matchParentSize())
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = dimens.space2xl, vertical = dimens.space2xl),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
        ) {
          Box(
            modifier =
              Modifier
                .size(dimens.navBarHeight)
                .clip(shapes.circle)
                .background(colors.onHeroSurface)
                .border(dimens.stroke, colors.goldAccent.copy(alpha = 0.85f), shapes.circle),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = colors.onHero,
              modifier = Modifier.size(dimens.iconXl),
            )
          }
          Text(
            text = stringResource(R.string.location_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onHero,
            textAlign = TextAlign.Center,
          )
          Text(
            text = stringResource(R.string.location_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onHeroMuted,
            textAlign = TextAlign.Center,
          )
        }
      }

      Column(modifier = Modifier.padding(dimens.screenPadding)) {
        Card(
          shape = shapes.cardLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = cardBorderStroke(),
          elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationRaised),
        ) {
          Column(
            modifier = Modifier.padding(dimens.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
          ) {
            VisualPrimaryActionButton(
              label = stringResource(R.string.location_allow_btn),
              subtitle = "কাছাকাছি সুন্নি মসজিদ স্বয়ংক্রিয়ভাবে খুঁজুন",
              icon = Icons.Default.LocationOn,
              tone = VisualButtonTone.GOLD,
              onClick = {
                launcher.launch(
                  arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                  ),
                )
              },
            )

            GoldOrnamentDivider()

            AnimatedVisibility(visible = permissionDenied) {
              Text(
                text = stringResource(R.string.location_denied_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
              )
            }

            PillSelectorField(
              label = stringResource(R.string.nearby_select_district),
              value = "${selectedDistrict.nameBn} (${selectedDistrict.nameEn})",
              onClick = { showDistrictSheet = true },
            )

            VisualTonalActionButton(
              label = stringResource(R.string.location_skip_district_btn),
              subtitle = "${selectedDistrict.nameBn} জেলা নিয়ে শুরু করুন",
              icon = Icons.Default.Directions,
              accentColor = MaterialTheme.colorScheme.primary,
              onClick = { viewModel.onDistrictSelectedFallback(selectedDistrict.code, onComplete) },
            )
          }
        }
      }
    }
  }

  if (showDistrictSheet) {
    ModalBottomSheet(
      onDismissRequest = { showDistrictSheet = false },
      shape = shapes.sheetTop,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(bottom = dimens.space3xl)) {
        Text(
          text = stringResource(R.string.nearby_select_district),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = dimens.space2xl, vertical = dimens.spaceMd),
        )
        LazyColumn(modifier = Modifier.height(dimens.sheetListHeight)) {
          items(districts, key = { it.code }) { d ->
            val isSelected = d.code == selectedDistrict.code
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable {
                    selectedDistrictCode = d.code
                    showDistrictSheet = false
                  }
                  .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${d.nameBn} (${d.nameEn})",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
              if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }
      }
    }
  }
}
