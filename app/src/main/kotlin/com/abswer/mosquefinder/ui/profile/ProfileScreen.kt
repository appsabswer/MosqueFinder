package com.abswer.mosquefinder.ui.profile

import android.app.Activity
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.data.local.DarkModePreference
import com.abswer.mosquefinder.domain.model.SubmissionStatus
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.ContributionStreakCard
import com.abswer.mosquefinder.ui.components.HeroAmbientGlowOverlay
import com.abswer.mosquefinder.ui.components.IslamicGeometricOverlay
import com.abswer.mosquefinder.ui.components.LegalInfoBottomSheet
import com.abswer.mosquefinder.ui.components.LegalInfoTopic
import com.abswer.mosquefinder.ui.components.PillSelectorField
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.VisualButtonTone
import com.abswer.mosquefinder.ui.components.VisualPrimaryActionButton
import com.abswer.mosquefinder.ui.components.VisualTonalActionButton
import com.abswer.mosquefinder.ui.components.animatedAuroraBackground
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.openExternalUrl
import com.abswer.mosquefinder.ui.theme.MasjidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  viewModel: ProfileViewModel,
  onOpenMySubmissions: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  onSignedOut: () -> Unit,
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
  val roleInfo by viewModel.roleInfo.collectAsStateWithLifecycle()
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val avatarBitmap by viewModel.avatarBitmap.collectAsStateWithLifecycle()
  val syncedDistricts by viewModel.syncedDistricts.collectAsStateWithLifecycle()
  val mySubmissions by viewModel.mySubmissions.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
  var activeChip by remember { mutableStateOf<AnimatedStatusChipData?>(null) }

  var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
  var showDistrictSheet by rememberSaveable { mutableStateOf(false) }
  var pendingRemoveDistrictCode by rememberSaveable { mutableStateOf<String?>(null) }
  var activeLegalTopic by rememberSaveable { mutableStateOf<LegalInfoTopic?>(null) }

  LaunchedEffect(Unit) {
    viewModel.refreshProfileAndRole()
  }

  LaunchedEffect(statusMessage) {
    statusMessage?.let { msg ->
      activeChip = AnimatedStatusChipData(BanglaNumberFormatter.toBangla(msg), StatusChipTone.INFO)
      viewModel.clearMessage()
    }
  }

  Scaffold { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding()),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(shapes.heroCompactBottom)
              .animatedAuroraBackground(),
        ) {
          IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
          HeroAmbientGlowOverlay(modifier = Modifier.matchParentSize())
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = dimens.cardPadding, vertical = dimens.sectionSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
          ) {
            Box(
              modifier =
                Modifier
                  .size(dimens.emblemBoxLg)
                  .clip(shapes.circle)
                  .background(colors.onHeroSurfaceStrong)
                  .border(dimens.stroke, colors.ctaGoldRim, shapes.circle),
              contentAlignment = Alignment.Center,
            ) {
              AnimatedContent(targetState = avatarBitmap, label = "profile_avatar") { bmp ->
                if (bmp != null) {
                  Image(
                    bitmap = bmp,
                    contentDescription = userProfile?.displayName ?: viewModel.fallbackDisplayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(shapes.circle),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = colors.onHero,
                    modifier = Modifier.size(dimens.iconXl),
                  )
                }
              }
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(dimens.space2xs),
            ) {
              val displayName =
                userProfile?.displayName?.ifBlank { viewModel.fallbackDisplayName }
                  ?: viewModel.fallbackDisplayName
              val displayEmail =
                userProfile?.email?.ifBlank { viewModel.fallbackEmail }
                  ?: viewModel.fallbackEmail
              Text(
                text = displayName.ifBlank { "ব্যবহারকারী" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onHero,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (displayEmail.isNotBlank()) {
                Text(
                  text = displayEmail,
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onHeroMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier.padding(dimens.screenPadding),
          verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
        ) {
          if (userProfile?.isBlocked == true) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = shapes.button,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = stringResource(R.string.blocked_account_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(dimens.cardPaddingCompact),
              )
            }
          }

          ContributionStreakCard(
            syncedDistrictCount = syncedDistricts.count { it.mosqueCount > 0 },
            approvedContributions = mySubmissions.count { it.status == SubmissionStatus.APPROVED },
            totalContributions = mySubmissions.size,
            onClick = onOpenMySubmissions,
          )

          if (roleInfo.role.canModerate) {
            VisualPrimaryActionButton(
              label = stringResource(R.string.profile_admin_panel),
              subtitle = "সাবমিশন যাচাই ও মসজিদ পরিচালনা করুন",
              icon = Icons.Default.AdminPanelSettings,
              tone = VisualButtonTone.GOLD,
              onClick = onOpenAdminPanel,
            )
          }

          VisualTonalActionButton(
            label = stringResource(R.string.profile_my_submissions),
            subtitle = "আপনার জমা দেওয়া মসজিদের অনুমোদন অবস্থা",
            icon = Icons.Default.History,
            accentColor = MaterialTheme.colorScheme.primary,
            onClick = onOpenMySubmissions,
          )

          Card(
            shape = shapes.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = cardBorderStroke(),
          ) {
            Column(
              modifier = Modifier.padding(dimens.cardPadding),
              verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
            ) {
              Text(
                stringResource(R.string.profile_dark_mode),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes =
                  listOf(
                    DarkModePreference.SYSTEM to "সিস্টেম",
                    DarkModePreference.LIGHT to "লাইট",
                    DarkModePreference.DARK to "ডার্ক",
                  )
                modes.forEachIndexed { idx, (mode, label) ->
                  SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                    selected = prefs.darkMode == mode,
                    onClick = { viewModel.setDarkMode(mode) },
                    label = {
                      Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                  )
                }
              }

              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = dimens.spaceMd)) {
                    Text(
                      text = "সিস্টেম ডাইনামিক কালার (Material You)",
                      style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                      text = "ওয়ালপেপার অনুযায়ী রঙ বদলায় (বন্ধ থাকলে ব্র্যান্ড এমারাল্ড থিম)",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Switch(
                    checked = prefs.dynamicColorEnabled,
                    onCheckedChange = viewModel::setDynamicColorEnabled,
                  )
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(stringResource(R.string.profile_large_font), style = MaterialTheme.typography.bodyLarge)
                Switch(
                  checked = prefs.largeFontEnabled,
                  onCheckedChange = viewModel::setLargeFont,
                )
              }
            }
          }

          Card(
            shape = shapes.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = cardBorderStroke(),
          ) {
            Column(
              modifier = Modifier.padding(dimens.cardPadding),
              verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
            ) {
              Text(
                stringResource(R.string.profile_offline_districts),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )

              PillSelectorField(
                label = "জেলা যোগ করুন",
                value = "অফলাইন সংরক্ষণের জন্য জেলা বাছুন",
                onClick = { showDistrictSheet = true },
              )

              syncedDistricts.forEach { meta ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(meta.districtNameBn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(
                      text =
                        BanglaNumberFormatter.toBangla(
                          "${meta.mosqueCount}টি মসজিদ • ভার্সন ${meta.version}",
                        ),
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(
                    onClick = { viewModel.syncDistrict(meta.districtCode) },
                    modifier = Modifier.size(dimens.minTouchTarget),
                  ) {
                    Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.btn_refresh))
                  }
                  IconButton(
                    onClick = { pendingRemoveDistrictCode = meta.districtCode },
                    modifier = Modifier.size(dimens.minTouchTarget),
                  ) {
                    Icon(
                      Icons.Default.Delete,
                      contentDescription = stringResource(R.string.btn_cancel),
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }

          val privacyUrl = stringResource(R.string.url_privacy_policy)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = { openExternalUrl(context, privacyUrl) }) {
              Text(
                text = stringResource(R.string.signin_read_privacy),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
            TextButton(onClick = { activeLegalTopic = LegalInfoTopic.TERMS_OF_SERVICE }) {
              Text(
                text = stringResource(R.string.signin_read_terms),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          TextButton(
            onClick = { activeLegalTopic = LegalInfoTopic.ACCOUNT_DELETION },
            modifier = Modifier.align(Alignment.CenterHorizontally),
          ) {
            Text(stringResource(R.string.profile_delete_web_link))
          }

          VisualTonalActionButton(
            label = stringResource(R.string.profile_sign_out),
            subtitle = "অ্যাকাউন্ট থেকে প্রস্থান করুন",
            icon = Icons.AutoMirrored.Filled.Logout,
            accentColor = colors.goldAccent,
            onClick = { viewModel.signOut(onSignedOut) },
          )

          VisualTonalActionButton(
            label = stringResource(R.string.profile_delete_account),
            subtitle = "স্থায়ীভাবে প্রোফাইল ও ডেটা মুছুন",
            icon = Icons.Default.DeleteForever,
            accentColor = colors.ctaDangerFg,
            onClick = { showDeleteDialog = true },
          )

          Spacer(modifier = Modifier.height(dimens.spaceLg))
        }
      }

      AnimatedStatusChipOverlay(
        chip = activeChip,
        onDismiss = { activeChip = null },
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
      )
    }
  }

  if (showDistrictSheet) {
    ModalBottomSheet(
      onDismissRequest = { showDistrictSheet = false },
      shape = shapes.sheetTop,
    ) {
      LazyColumn(modifier = Modifier.height(dimens.sheetListHeight).padding(bottom = dimens.space3xl)) {
        items(viewModel.allDistricts, key = { it.code }) { d ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable {
                  showDistrictSheet = false
                  viewModel.syncDistrict(d.code)
                }
                .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
          ) {
            Text("${d.nameBn} (${d.nameEn})", style = MaterialTheme.typography.bodyLarge)
          }
        }
      }
    }
  }

  pendingRemoveDistrictCode?.let { targetCode ->
    val targetName = syncedDistricts.firstOrNull { it.districtCode == targetCode }?.districtNameBn ?: targetCode
    AlertDialog(
      onDismissRequest = { pendingRemoveDistrictCode = null },
      title = { Text("অফলাইন প্যাক মুছবেন?") },
      text = { Text("$targetName জেলার সংরক্ষিত অফলাইন মসজিদ ডেটা ফোন থেকে মুছে যাবে।") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.removeOfflineDistrict(targetCode)
            pendingRemoveDistrictCode = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          shape = shapes.buttonCompact,
        ) {
          Text("মুছে ফেলুন")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingRemoveDistrictCode = null }) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text(stringResource(R.string.profile_delete_confirm_title)) },
      text = { Text(stringResource(R.string.profile_delete_confirm_msg)) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            val activity = context as? Activity ?: return@Button
            viewModel.deleteAccount(activity, onSignedOut)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          shape = shapes.button,
        ) {
          Text(stringResource(R.string.profile_delete_confirm_btn))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }

  activeLegalTopic?.let { topic ->
    LegalInfoBottomSheet(
      topic = topic,
      onDismiss = { activeLegalTopic = null },
      onRequestAccountDeletion = { showDeleteDialog = true },
    )
  }
}
