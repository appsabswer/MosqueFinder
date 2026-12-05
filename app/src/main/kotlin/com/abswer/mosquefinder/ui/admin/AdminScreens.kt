package com.abswer.mosquefinder.ui.admin

import android.content.ClipData
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.data.local.AdminMediaHostStore
import com.abswer.mosquefinder.data.local.MediaHostConfig
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.domain.model.UserRole
import com.abswer.mosquefinder.ui.components.AnimatedEmptyStateView
import com.abswer.mosquefinder.ui.components.AnimatedNumericText
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.EmptyIllustrationKind
import com.abswer.mosquefinder.ui.components.MAP_LIBRE_STYLE_URL
import com.abswer.mosquefinder.ui.components.PillSelectorField
import com.abswer.mosquefinder.ui.components.ShimmerMosqueList
import com.abswer.mosquefinder.ui.components.StaggeredAnimatedItem
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.emeraldTopAppBarColors
import com.abswer.mosquefinder.ui.components.formatDistanceBn
import com.abswer.mosquefinder.ui.components.reportReasonLabel
import com.abswer.mosquefinder.ui.components.trustBadgeLabel
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  viewModel: AdminViewModel,
  onBack: () -> Unit,
  onOpenReview: (String) -> Unit,
  onOpenMosqueDetail: (String) -> Unit,
  onOpenBrowseSearch: () -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val roleInfo by viewModel.roleInfo.collectAsStateWithLifecycle()
  var activeChip by remember { mutableStateOf<AnimatedStatusChipData?>(null) }
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

  LaunchedEffect(uiState.message) {
    uiState.message?.let { msg ->
      activeChip = AnimatedStatusChipData(msg, StatusChipTone.INFO)
      viewModel.clearMessage()
    }
  }

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.admin_title), fontWeight = FontWeight.Bold) },
        colors = emeraldTopAppBarColors(),
        scrollBehavior = scrollBehavior,
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
          }
        },
        actions = {
          IconButton(onClick = viewModel::refreshAll) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.btn_refresh))
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading || uiState.isActionInProgress) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        val tabs =
          listOf(
            stringResource(R.string.admin_tab_dashboard),
            BanglaNumberFormatter.toBangla(stringResource(R.string.admin_tab_pending, uiState.pendingSubmissions.size)),
            BanglaNumberFormatter.toBangla(stringResource(R.string.admin_tab_reports, uiState.openReports.size)),
            stringResource(R.string.admin_tab_users),
            stringResource(R.string.admin_tab_export),
          )

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab) {
          tabs.forEachIndexed { idx, title ->
            Tab(
              selected = selectedTab == idx,
              onClick = { selectedTab = idx },
              text = { Text(title) },
            )
          }
        }

        when (selectedTab) {
          0 -> AdminDashboardTab(
            uiState = uiState,
            onOpenPendingTab = { selectedTab = 1 },
            onOpenReportsTab = { selectedTab = 2 },
            onOpenBrowseSearch = onOpenBrowseSearch,
          )
          1 -> AdminPendingTab(
            uiState = uiState,
            viewModel = viewModel,
            onOpenReview = { id ->
              viewModel.openReview(id)
              onOpenReview(id)
            },
          )
          2 -> AdminReportsTab(
            uiState = uiState,
            viewModel = viewModel,
            onOpenMosqueDetail = onOpenMosqueDetail,
          )
          3 -> AdminUsersTab(roleInfo.role == UserRole.SUPER_ADMIN, viewModel = viewModel)
          4 -> AdminExportTab(viewModel = viewModel)
        }
      }

      AnimatedStatusChipOverlay(
        chip = activeChip,
        onDismiss = { activeChip = null },
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }
  }
}

@Composable
private fun AdminDashboardTab(
  uiState: AdminUiState,
  onOpenPendingTab: () -> Unit,
  onOpenReportsTab: () -> Unit,
  onOpenBrowseSearch: () -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val totalPublished = uiState.catalogDistricts.values.sumOf { it.count }
  LazyColumn(
    contentPadding = PaddingValues(dimens.screenPadding),
    verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        AdminKpiCard(
          label = "প্রকাশিত",
          value = BanglaNumberFormatter.toBangla(totalPublished),
          bg = MaterialTheme.colorScheme.primaryContainer,
          fg = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.weight(1f),
        )
        AdminKpiCard(
          label = "পেন্ডিং",
          value = BanglaNumberFormatter.toBangla(uiState.pendingSubmissions.size),
          bg = MaterialTheme.colorScheme.secondaryContainer,
          fg = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.weight(1f),
        )
        AdminKpiCard(
          label = "রিপোর্ট",
          value = BanglaNumberFormatter.toBangla(uiState.openReports.size),
          bg = MaterialTheme.colorScheme.errorContainer,
          fg = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.weight(1f),
        )
      }
    }
    if (uiState.pendingSubmissions.isNotEmpty()) {
      item {
        Button(
          onClick = onOpenPendingTab,
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth().height(dimens.buttonHeight),
        ) {
          Text(
            text = BanglaNumberFormatter.toBangla("পেন্ডিং সাবমিশন (${uiState.pendingSubmissions.size}টি) রিভিউ ও অনুমোদন করুন"),
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
    if (uiState.openReports.isNotEmpty()) {
      item {
        OutlinedButton(
          onClick = onOpenReportsTab,
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = BanglaNumberFormatter.toBangla("খোলা রিপোর্ট (${uiState.openReports.size}টি) দেখুন"),
          )
        }
      }
    }
    if (totalPublished > 0) {
      item {
        OutlinedButton(
          onClick = onOpenBrowseSearch,
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("প্রকাশিত মসজিদ খুঁজুন ও এডিট করুন")
        }
      }
    } else if (!uiState.isLoading) {
      item {
        AnimatedEmptyStateView(
          kind = EmptyIllustrationKind.ADMIN,
          icon = Icons.Default.CloudDone,
          message = "এখনো কোনো জেলা প্রকাশিত হয়নি",
          subtitle = "সাবমিশন অনুমোদন করলে জেলা প্যাক এখানে দেখা যাবে।",
        )
      }
    }
    itemsIndexed(uiState.catalogDistricts.values.sortedByDescending { it.count }) { idx, d ->
      StaggeredAnimatedItem(index = idx) {
        Card(
          shape = shapes.cardCompact,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = cardBorderStroke(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(dimens.cardPaddingCompact),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${d.districtNameBn} (${d.districtCode})",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
            )
            Text(
              text = BanglaNumberFormatter.toBangla("${d.count}টি • v${d.version}"),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdminKpiCard(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  Surface(
    modifier = modifier,
    color = bg,
    shape = MasjidTheme.shapes.cardElevated,
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPaddingCompact),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AnimatedNumericText(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = fg,
      )
      Text(label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1, softWrap = false)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminPendingTab(
  uiState: AdminUiState,
  viewModel: AdminViewModel,
  onOpenReview: (String) -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  var showDistSheet by rememberSaveable { mutableStateOf(false) }
  val filtered =
    remember(uiState.pendingSubmissions, uiState.selectedDistrictFilter) {
      val code = uiState.selectedDistrictFilter
      if (code == null) uiState.pendingSubmissions else uiState.pendingSubmissions.filter { it.detail.districtCode == code }
    }

  Column(modifier = Modifier.fillMaxSize()) {
    val label =
      viewModel.allDistricts.firstOrNull { it.code == uiState.selectedDistrictFilter }?.nameBn
        ?: stringResource(R.string.search_district_all)
    Box(modifier = Modifier.padding(dimens.screenPadding)) {
      PillSelectorField(
        label = stringResource(R.string.nearby_select_district),
        value = label,
        onClick = { showDistSheet = true },
      )
    }

    when {
      uiState.isLoading && filtered.isEmpty() -> {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = dimens.screenPadding)) {
          ShimmerMosqueList(count = 2)
        }
      }
      filtered.isEmpty() -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          AnimatedEmptyStateView(
            kind = EmptyIllustrationKind.ADMIN,
            icon = Icons.Default.PendingActions,
            message = "কোনো পেন্ডিং সাবমিশন নেই।",
          )
        }
      }
      else -> {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = dimens.screenPadding, vertical = dimens.spaceXs),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
        ) {
          itemsIndexed(filtered, key = { _, item -> item.id }) { idx, sub ->
            StaggeredAnimatedItem(index = idx) {
              Card(
                onClick = { onOpenReview(sub.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = shapes.cardElevated,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = cardBorderStroke(),
              ) {
                Column(
                  modifier = Modifier.padding(dimens.cardPadding),
                  verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = sub.detail.nameBn,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1f),
                    )
                    if (!sub.targetMosqueId.isNullOrBlank()) {
                      Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = shapes.pill,
                      ) {
                        Text(
                          text = "তথ্য সংশোধন",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onPrimaryContainer,
                          fontWeight = FontWeight.Bold,
                          modifier =
                            Modifier.padding(
                              horizontal = dimens.chipSmallPadH,
                              vertical = dimens.space2xs,
                            ),
                        )
                      }
                    }
                  }
                  Text(sub.detail.fullAddressBn(), style = MaterialTheme.typography.bodyMedium)
                  Text(
                    text = "প্রেরক: ${sub.submittedByName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showDistSheet) {
    ModalBottomSheet(onDismissRequest = { showDistSheet = false }, shape = shapes.sheetTop) {
      LazyColumn(modifier = Modifier.height(dimens.sheetListHeight).padding(bottom = dimens.space3xl)) {
        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable {
                  showDistSheet = false
                  viewModel.setDistrictFilter(null)
                }
                .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(stringResource(R.string.search_district_all), style = MaterialTheme.typography.bodyLarge)
            if (uiState.selectedDistrictFilter == null) Icon(Icons.Default.Check, contentDescription = null)
          }
        }
        items(viewModel.allDistricts, key = { it.code }) { d ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable {
                  showDistSheet = false
                  viewModel.setDistrictFilter(d.code)
                }
                .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(d.nameBn, style = MaterialTheme.typography.bodyLarge)
            if (uiState.selectedDistrictFilter == d.code) Icon(Icons.Default.Check, contentDescription = null)
          }
        }
      }
    }
  }
}

@Composable
private fun AdminReportsTab(
  uiState: AdminUiState,
  viewModel: AdminViewModel,
  onOpenMosqueDetail: (String) -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  if (uiState.isLoading && uiState.openReports.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize().padding(dimens.screenPadding)) {
      ShimmerMosqueList(count = 2)
    }
    return
  }
  if (uiState.openReports.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      AnimatedEmptyStateView(
        kind = EmptyIllustrationKind.ADMIN,
        icon = Icons.Default.CheckCircle,
        message = "কোনো খোলা রিপোর্ট নেই।",
        actionLabel = stringResource(R.string.btn_refresh),
        onAction = viewModel::refreshAll,
      )
    }
    return
  }
  LazyColumn(
    contentPadding = PaddingValues(dimens.screenPadding),
    verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
  ) {
    itemsIndexed(uiState.openReports, key = { _, rep -> rep.id }) { idx, rep ->
      StaggeredAnimatedItem(index = idx) {
        Card(
          shape = shapes.cardElevated,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = cardBorderStroke(),
        ) {
          Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
          ) {
            Text(rep.mosqueNameBn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              text = reportReasonLabel(rep.reason),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.error,
            )
            if (rep.details.isNotBlank()) {
              Text(rep.details, style = MaterialTheme.typography.bodyMedium)
            }
            if (rep.mosqueId.isNotBlank()) {
              OutlinedButton(
                onClick = { onOpenMosqueDetail(rep.mosqueId) },
                shape = shapes.buttonCompact,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text("মসজিদ দেখুন ও তথ্য এডিট করুন")
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
              Button(onClick = { viewModel.resolveReport(rep.id, "resolved") }, shape = shapes.buttonCompact) {
                Text("সমাধান হয়েছে")
              }
              OutlinedButton(onClick = { viewModel.resolveReport(rep.id, "dismissed") }, shape = shapes.buttonCompact) {
                Text("খারিজ করুন")
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminUsersTab(isSuperAdmin: Boolean, viewModel: AdminViewModel) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  var blockUid by rememberSaveable { mutableStateOf("") }
  var modUid by rememberSaveable { mutableStateOf("") }
  var selectedDistrictCode by rememberSaveable { mutableStateOf("BD-13") }
  var showDistSheet by rememberSaveable { mutableStateOf(false) }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(dimens.screenPadding),
    verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
  ) {
    Card(
      shape = shapes.cardElevated,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = cardBorderStroke(),
    ) {
      Column(
        modifier = Modifier.padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
      ) {
        Text(stringResource(R.string.admin_block_user_uid), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(
          value = blockUid,
          onValueChange = { blockUid = it },
          label = { Text("User UID") },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
          Button(
            onClick = { viewModel.setUserBlocked(blockUid, true) },
            enabled = blockUid.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = shapes.buttonCompact,
            modifier = Modifier.weight(1f),
          ) {
            Text("ব্লক করুন")
          }
          OutlinedButton(
            onClick = { viewModel.setUserBlocked(blockUid, false) },
            enabled = blockUid.isNotBlank(),
            shape = shapes.buttonCompact,
            modifier = Modifier.weight(1f),
          ) {
            Text("আনব্লক করুন")
          }
        }
      }
    }

    if (isSuperAdmin) {
      Card(
        shape = shapes.cardElevated,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = cardBorderStroke(),
      ) {
        Column(
          modifier = Modifier.padding(dimens.cardPadding),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
        ) {
          Text(stringResource(R.string.admin_assign_moderator), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          OutlinedTextField(
            value = modUid,
            onValueChange = { modUid = it },
            label = { Text("Target User UID") },
            shape = shapes.button,
            modifier = Modifier.fillMaxWidth(),
          )
          val dName = viewModel.allDistricts.firstOrNull { it.code == selectedDistrictCode }?.nameBn ?: selectedDistrictCode
          PillSelectorField(
            label = stringResource(R.string.nearby_select_district),
            value = "$dName ($selectedDistrictCode)",
            onClick = { showDistSheet = true },
          )
          Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
            Button(
              onClick = {
                viewModel.assignDistrictModerator(
                  modUid,
                  UserRole.DISTRICT_MODERATOR,
                  listOf(selectedDistrictCode),
                )
              },
              enabled = modUid.isNotBlank(),
              shape = shapes.buttonCompact,
              modifier = Modifier.weight(1f),
            ) {
              Text("মডারেটর নিয়োগ")
            }
            OutlinedButton(
              onClick = { viewModel.assignDistrictModerator(modUid, UserRole.USER, emptyList()) },
              enabled = modUid.isNotBlank(),
              shape = shapes.buttonCompact,
              modifier = Modifier.weight(1f),
            ) {
              Text("রোল সরান")
            }
          }
        }
      }
    }
  }

  if (showDistSheet) {
    ModalBottomSheet(onDismissRequest = { showDistSheet = false }, shape = shapes.sheetTop) {
      LazyColumn(modifier = Modifier.height(dimens.sheetListHeight).padding(bottom = dimens.space3xl)) {
        items(viewModel.allDistricts, key = { it.code }) { d ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable {
                  selectedDistrictCode = d.code
                  showDistSheet = false
                }
                .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
          ) {
            Text("${d.nameBn} (${d.code})", style = MaterialTheme.typography.bodyLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun AdminExportTab(viewModel: AdminViewModel) {
  val context = LocalContext.current
  val clipboard = LocalClipboard.current
  val scope = rememberCoroutineScope()
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val savedMedia by viewModel.mediaHostConfig.collectAsStateWithLifecycle()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  var ghOwner by remember(savedMedia) { mutableStateOf(savedMedia.githubOwner) }
  var ghRepo by remember(savedMedia) { mutableStateOf(savedMedia.githubRepo) }
  var ghBranch by remember(savedMedia) { mutableStateOf(savedMedia.githubBranch) }
  var ghToken by remember(savedMedia) { mutableStateOf(savedMedia.githubToken) }
  var showGhToken by remember { mutableStateOf(false) }
  var useJsDelivr by remember(savedMedia) { mutableStateOf(savedMedia.useJsDelivrCdn) }

  var glBaseUrl by remember(savedMedia) { mutableStateOf(savedMedia.gitlabBaseUrl) }
  var glProject by remember(savedMedia) { mutableStateOf(savedMedia.gitlabProject) }
  var glBranch by remember(savedMedia) { mutableStateOf(savedMedia.gitlabBranch) }
  var glToken by remember(savedMedia) { mutableStateOf(savedMedia.gitlabToken) }
  var showGlToken by remember { mutableStateOf(false) }
  var showGitLabSection by remember(savedMedia) { mutableStateOf(savedMedia.isGitLabConfigured) }
  var copiedNotice by remember { mutableStateOf(false) }

  val jsonLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) viewModel.exportJsonToUri(context, uri)
    }
  val csvLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
      if (uri != null) viewModel.exportCsvToUri(context, uri)
    }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(dimens.screenPadding),
    verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
  ) {
    Card(
      shape = shapes.cardElevated,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = cardBorderStroke(),
    ) {
      Column(
        modifier = Modifier.padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
        ) {
          Icon(
            imageVector = Icons.Default.CloudDone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "GitHub ও GitLab ছবি হোস্টিং (পদ্ধতি ক)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        Surface(
          color =
            if (savedMedia.isGitHubConfigured) colors.badgeVerifiedBg
            else MaterialTheme.colorScheme.surfaceVariant,
          shape = shapes.pill,
        ) {
          Text(
            text =
              when {
                savedMedia.isGitHubConfigured && savedMedia.isGitLabConfigured ->
                  "সক্রিয়: GitHub (${savedMedia.githubOwner}/${savedMedia.githubRepo}) + GitLab মিরর"
                savedMedia.isGitHubConfigured ->
                  "সক্রিয়: GitHub (${savedMedia.githubOwner}/${savedMedia.githubRepo})"
                else -> "সেটআপ করা নেই — বর্তমানে Firestore-এ ছবি সংরক্ষিত হচ্ছে"
              },
            style = MaterialTheme.typography.labelMedium,
            color =
              if (savedMedia.isGitHubConfigured) colors.badgeVerifiedFg
              else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = dimens.chipPadH, vertical = dimens.chipSmallPadV),
          )
        }
        Text(
          text = "Token শুধু আপনার এই ডিভাইসে এনক্রিপ্টেড অবস্থায় থাকবে (APK-তে নয়)। আপনি মসজিদ অনুমোদন করলে ছবি অটোমেটিক GitHub-এ (ও চাইলে GitLab-এ) আপলোড হয়ে অ্যাপে সরাসরি দেখাবে।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = ghOwner,
          onValueChange = { ghOwner = it },
          label = { Text("GitHub ইউজারনেম / Org (যেমন: abswer)") },
          singleLine = true,
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
          OutlinedTextField(
            value = ghRepo,
            onValueChange = { ghRepo = it },
            label = { Text("GitHub Repo নাম") },
            singleLine = true,
            shape = shapes.button,
            modifier = Modifier.weight(1.4f),
          )
          OutlinedTextField(
            value = ghBranch,
            onValueChange = { ghBranch = it },
            label = { Text("Branch") },
            singleLine = true,
            shape = shapes.button,
            modifier = Modifier.weight(0.8f),
          )
        }
        OutlinedTextField(
          value = ghToken,
          onValueChange = { ghToken = it },
          label = { Text("GitHub PAT (Contents: Read & Write)") },
          singleLine = true,
          visualTransformation = if (showGhToken) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showGhToken = !showGhToken }) {
              Icon(
                imageVector = if (showGhToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = null,
              )
            }
          },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("jsDelivr CDN ব্যবহার করুন", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("দ্রুত লোডিং + সমস্যা হলে অটো Raw ফলব্যাক", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(checked = useJsDelivr, onCheckedChange = { useJsDelivr = it })
        }

        HorizontalDivider()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "GitLab অটো-মিরর (ঐচ্ছিক)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          TextButton(onClick = { showGitLabSection = !showGitLabSection }) {
            Text(if (showGitLabSection) "লুকান" else "সেটআপ করুন")
          }
        }
        if (showGitLabSection) {
          OutlinedTextField(
            value = glBaseUrl,
            onValueChange = { glBaseUrl = it },
            label = { Text("GitLab Host URL") },
            singleLine = true,
            shape = shapes.button,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
            OutlinedTextField(
              value = glProject,
              onValueChange = { glProject = it },
              label = { Text("Project ID বা user/repo") },
              singleLine = true,
              shape = shapes.button,
              modifier = Modifier.weight(1.4f),
            )
            OutlinedTextField(
              value = glBranch,
              onValueChange = { glBranch = it },
              label = { Text("Branch") },
              singleLine = true,
              shape = shapes.button,
              modifier = Modifier.weight(0.8f),
            )
          }
          OutlinedTextField(
            value = glToken,
            onValueChange = { glToken = it },
            label = { Text("GitLab Project/Personal Token (write_repository)") },
            singleLine = true,
            visualTransformation = if (showGlToken) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showGlToken = !showGlToken }) {
                Icon(
                  imageVector = if (showGlToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = null,
                )
              }
            },
            shape = shapes.button,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedButton(
          onClick = {
            val yaml =
              AdminMediaHostStore.buildGitLabMirrorWorkflowYaml(
                gitlabProjectPath =
                  glProject.ifBlank {
                    "${ghOwner.ifBlank { MediaHostConfig.DEFAULT_GITHUB_OWNER }}/${ghRepo.ifBlank { MediaHostConfig.DEFAULT_GITHUB_REPO }}"
                  },
                branch = ghBranch,
              )
            scope.launch {
              clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("mirror-to-gitlab.yml", yaml)))
            }
            copiedNotice = true
          },
          shape = shapes.buttonCompact,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null)
          Spacer(modifier = Modifier.padding(dimens.spaceXs))
          Text(
            if (copiedNotice) "GitHub Action YAML কপি হয়েছে!"
            else "GitHub -> GitLab Action YAML কপি করুন",
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
          Button(
            onClick = {
              viewModel.testAndSaveMediaHost(
                MediaHostConfig(
                  githubOwner = ghOwner,
                  githubRepo = ghRepo,
                  githubBranch = ghBranch,
                  githubToken = ghToken,
                  useJsDelivrCdn = useJsDelivr,
                  gitlabBaseUrl = glBaseUrl,
                  gitlabProject = glProject,
                  gitlabBranch = glBranch,
                  gitlabToken = glToken,
                ),
              )
            },
            enabled = !uiState.isActionInProgress,
            shape = shapes.button,
            modifier = Modifier.weight(1f),
          ) {
            Text("যাচাই ও সেভ")
          }
          if (savedMedia.isGitHubConfigured) {
            OutlinedButton(
              onClick = viewModel::clearMediaHost,
              enabled = !uiState.isActionInProgress,
              shape = shapes.button,
            ) {
              Text("মুছুন")
            }
          }
        }
      }
    }

    Card(
      shape = shapes.cardElevated,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = cardBorderStroke(),
    ) {
      Column(
        modifier = Modifier.padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
      ) {
        Text(
          "Spark ফ্রি প্ল্যানে ব্যাকআপ রাখতে সব জেলার মসজিদ তথ্য JSON অথবা CSV হিসেবে ফোনে সংরক্ষণ করুন।",
          style = MaterialTheme.typography.bodyLarge,
        )
        Button(
          onClick = { jsonLauncher.launch("sunni_masjids_backup.json") },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(R.string.admin_export_json))
        }
        OutlinedButton(
          onClick = { csvLauncher.launch("sunni_masjids_backup.csv") },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(R.string.admin_export_csv))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReviewScreen(
  submissionId: String,
  viewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val sub = uiState.activeReview ?: uiState.pendingSubmissions.firstOrNull { it.id == submissionId }
  var activeChip by remember { mutableStateOf<AnimatedStatusChipData?>(null) }

  LaunchedEffect(submissionId) {
    if (uiState.activeReview?.id != submissionId) {
      viewModel.openReview(submissionId)
    }
  }

  LaunchedEffect(uiState.message) {
    uiState.message?.let { msg ->
      activeChip = AnimatedStatusChipData(msg, StatusChipTone.INFO)
      viewModel.clearMessage()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.admin_review_title), fontWeight = FontWeight.Bold) },
        colors = emeraldTopAppBarColors(),
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
          }
        },
      )
    },
  ) { innerPadding ->
    if (sub == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(dimens.screenPadding)) {
        ShimmerMosqueList(count = 2)
      }
      return@Scaffold
    }

    var editedNameBn by rememberSaveable(sub.id) { mutableStateOf(sub.detail.nameBn) }
    var editedVillage by rememberSaveable(sub.id) { mutableStateOf(sub.detail.villageOrArea) }
    var editedUpazila by rememberSaveable(sub.id) { mutableStateOf(sub.detail.upazila) }
    var selectedBadgeName by rememberSaveable(sub.id) { mutableStateOf(TrustBadge.APPROVED.name) }
    val selectedBadge = TrustBadge.entries.firstOrNull { it.name == selectedBadgeName } ?: TrustBadge.APPROVED
    var checkAkida by rememberSaveable(sub.id) { mutableStateOf(false) }
    var checkLocation by rememberSaveable(sub.id) { mutableStateOf(false) }
    var checkNoDuplicate by rememberSaveable(sub.id) { mutableStateOf(false) }
    var reasonText by rememberSaveable(sub.id) { mutableStateOf("") }

    val pinColor = colors.mapClusterFill
    val pinStroke = colors.mapPinStroke
    val pinRadius = dimens.mapReviewPinRadius
    val strokeWidth = dimens.stroke

    val mapState =
      rememberMapState(
        baseStyle = BaseStyle.Uri(MAP_LIBRE_STYLE_URL),
        initialCameraPosition =
          CameraPosition(
            center = Position(latitude = sub.detail.lat, longitude = sub.detail.lng),
            zoom = 16.0,
          ),
      ) {
        val pinJson =
          remember(sub.detail.lat, sub.detail.lng) {
            buildJsonObject {
              put("type", JsonPrimitive("FeatureCollection"))
              put(
                "features",
                buildJsonArray {
                  add(
                    buildJsonObject {
                      put("type", JsonPrimitive("Feature"))
                      put(
                        "geometry",
                        buildJsonObject {
                          put("type", JsonPrimitive("Point"))
                          put(
                            "coordinates",
                            JsonArray(
                              listOf(
                                JsonPrimitive(sub.detail.lng),
                                JsonPrimitive(sub.detail.lat),
                              ),
                            ),
                          )
                        },
                      )
                      put("properties", buildJsonObject { })
                    },
                  )
                },
              )
            }.toString()
          }
        val src = rememberGeoJsonSource(data = GeoJsonData.JsonString(pinJson))
        CircleLayer(
          id = "review-pin-layer",
          source = src,
          color = const(pinColor),
          radius = const(pinRadius),
          strokeColor = const(pinStroke),
          strokeWidth = const(strokeWidth),
        )
      }

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
      ) {
        if (uiState.isActionInProgress) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (!sub.targetMosqueId.isNullOrBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = shapes.button,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "এটি ইতিমধ্যে প্রকাশিত মসজিদের তথ্য সংশোধন প্রস্তাব — অনুমোদন করলে মূল মসজিদটি আপডেট হবে।",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(dimens.spaceLg),
            )
          }
        }

        Box(modifier = Modifier.fillMaxWidth().height(dimens.mapMiniHeight).clip(shapes.input)) {
          MaplibreMap(state = mapState, modifier = Modifier.fillMaxSize())
        }

        if (uiState.reviewDuplicates.isNotEmpty()) {
          Card(
            shape = shapes.input,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          ) {
            Column(
              modifier = Modifier.padding(dimens.cardPaddingCompact),
              verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.padding(dimens.spaceXs))
                Text(
                  text = stringResource(R.string.admin_duplicate_warning),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
              uiState.reviewDuplicates.forEach { dup ->
                Text(
                  text = "• ${dup.nameBn} (${formatDistanceBn(dup.distanceKm) ?: ""})",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }

        uiState.reviewPhoto?.let { bmp ->
          Image(
            bitmap = bmp,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(dimens.photoPreviewHeight)
                .clip(shapes.button),
          )
        }

        OutlinedTextField(
          value = editedNameBn,
          onValueChange = { editedNameBn = it },
          label = { Text(stringResource(R.string.field_name_bn_req)) },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = editedVillage,
          onValueChange = { editedVillage = it },
          label = { Text(stringResource(R.string.field_village_req)) },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = editedUpazila,
          onValueChange = { editedUpazila = it },
          label = { Text(stringResource(R.string.field_upazila_req)) },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )

        Text("ইমাম: ${sub.detail.officials.imamInfo.ifBlank { "—" }}", style = MaterialTheme.typography.bodyMedium)
        Text("খতিব: ${sub.detail.officials.khatibInfo.ifBlank { "—" }}", style = MaterialTheme.typography.bodyMedium)

        HorizontalDivider()
        Text(stringResource(R.string.admin_select_badge), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        listOf(TrustBadge.FIELD_VERIFIED, TrustBadge.COMMUNITY_CONFIRMED, TrustBadge.APPROVED).forEach { badge ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(shapes.chip)
                .clickable { selectedBadgeName = badge.name },
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(selected = selectedBadge == badge, onClick = { selectedBadgeName = badge.name })
            Text(trustBadgeLabel(badge))
          }
        }

        HorizontalDivider()
        Text(stringResource(R.string.admin_checklist_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.fillMaxWidth().clip(shapes.chip).clickable { checkAkida = !checkAkida },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = checkAkida, onCheckedChange = { checkAkida = it })
          Text(stringResource(R.string.admin_check_ahle_sunnat))
        }
        Row(
          modifier = Modifier.fillMaxWidth().clip(shapes.chip).clickable { checkLocation = !checkLocation },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = checkLocation, onCheckedChange = { checkLocation = it })
          Text(stringResource(R.string.admin_check_location))
        }
        Row(
          modifier = Modifier.fillMaxWidth().clip(shapes.chip).clickable { checkNoDuplicate = !checkNoDuplicate },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = checkNoDuplicate, onCheckedChange = { checkNoDuplicate = it })
          Text(stringResource(R.string.admin_check_no_duplicate))
        }

        Button(
          onClick = {
            val updatedDetail =
              sub.detail.copy(
                nameBn = editedNameBn.trim(),
                villageOrArea = editedVillage.trim(),
                upazila = editedUpazila.trim(),
              )
            viewModel.approveSubmission(sub, updatedDetail, selectedBadge, onDone = onBack)
          },
          enabled =
            editedNameBn.isNotBlank() &&
              editedVillage.isNotBlank() &&
              editedUpazila.isNotBlank() &&
              checkAkida &&
              checkLocation &&
              checkNoDuplicate &&
              !uiState.isActionInProgress,
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth().height(dimens.buttonHeight),
        ) {
          Text(stringResource(R.string.admin_approve_btn))
        }

        OutlinedTextField(
          value = reasonText,
          onValueChange = { reasonText = it },
          label = { Text(stringResource(R.string.admin_reason_hint)) },
          shape = shapes.button,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
          OutlinedButton(
            onClick = { viewModel.requestRevision(sub.id, reasonText, onDone = onBack) },
            enabled = reasonText.isNotBlank() && !uiState.isActionInProgress,
            shape = shapes.button,
            modifier = Modifier.weight(1f),
          ) {
            Text(stringResource(R.string.admin_request_revision_btn))
          }
          OutlinedButton(
            onClick = { viewModel.rejectSubmission(sub.id, reasonText, sub.hasPhoto, onDone = onBack) },
            enabled = reasonText.isNotBlank() && !uiState.isActionInProgress,
            shape = shapes.button,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.weight(1f),
          ) {
            Text(stringResource(R.string.admin_reject_btn))
          }
        }
      }

      AnimatedStatusChipOverlay(
        chip = activeChip,
        onDismiss = { activeChip = null },
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }
  }
}
