package com.abswer.mosquefinder.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.ui.components.AnimatedEmptyStateView
import com.abswer.mosquefinder.ui.components.AnimatedNumericText
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.EmptyIllustrationKind
import com.abswer.mosquefinder.ui.components.MosqueSummaryCard
import com.abswer.mosquefinder.ui.components.PillSelectorField
import com.abswer.mosquefinder.ui.components.ShimmerMosqueList
import com.abswer.mosquefinder.ui.components.SmartSearchField
import com.abswer.mosquefinder.ui.components.StaggeredAnimatedItem
import com.abswer.mosquefinder.ui.components.emeraldTopAppBarColors
import com.abswer.mosquefinder.ui.components.openGoogleMapsDirections
import com.abswer.mosquefinder.ui.components.trustBadgeLabel
import com.abswer.mosquefinder.ui.theme.MasjidTheme

private enum class SearchSheetMode { NONE, DIVISION, DISTRICT, UPAZILA }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseSearchScreen(
  viewModel: BrowseSearchViewModel,
  onBack: () -> Unit,
  onOpenMosqueDetail: (String) -> Unit,
) {
  val context = LocalContext.current
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val filter by viewModel.filter.collectAsStateWithLifecycle()
  val results by viewModel.results.collectAsStateWithLifecycle()
  var activeSheetName by rememberSaveable { mutableStateOf(SearchSheetMode.NONE.name) }
  val activeSheet = SearchSheetMode.entries.firstOrNull { it.name == activeSheetName } ?: SearchSheetMode.NONE
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

  val districts = remember(filter.selectedDivisionCode) { viewModel.districtsForCurrentDivision() }
  val upazilas = remember(filter.selectedDistrictCode) { viewModel.upazilasForCurrentDistrict() }

  val searchPlaceholders =
    remember {
      listOf(
        "নাম, এলাকা বা ইমামের নাম লিখুন…",
        "জামে, পাঞ্জেগানা বা খানকাহ খুঁজুন…",
        "উপজেলা বা ল্যান্ডমার্ক দিয়ে খুঁজুন…",
      )
    }
  val smartSuggestions =
    remember {
      listOf("জামে", "সুন্নিয়া", "মাদরাসা", "খানকাহ", "চট্টগ্রাম", "ঢাকা")
    }

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.search_title), fontWeight = FontWeight.Bold) },
        colors = emeraldTopAppBarColors(),
        scrollBehavior = scrollBehavior,
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
          }
        },
        actions = {
          if (filter.selectedDistrictCode != null) {
            IconButton(onClick = { viewModel.syncSelectedDistrict() }) {
              Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.search_sync_district_btn))
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
    ) {
      AnimatedVisibility(visible = filter.isSyncing && results.isNotEmpty()) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      }

      Column(
        modifier =
          Modifier.padding(
            horizontal = dimens.screenPadding,
            vertical = dimens.spaceSm,
          ),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
      ) {
        SmartSearchField(
          query = filter.query,
          onQueryChange = viewModel::setQuery,
          suggestions = smartSuggestions,
          animatedPlaceholders = searchPlaceholders,
          onSuggestionSelected = viewModel::setQuery,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
          val divLabel =
            viewModel.divisions.firstOrNull { it.code == filter.selectedDivisionCode }?.nameBn
              ?: stringResource(R.string.search_division_all)
          val distLabel =
            districts.firstOrNull { it.code == filter.selectedDistrictCode }?.nameBn
              ?: stringResource(R.string.search_district_all)

          PillSelectorField(
            label = "বিভাগ",
            value = divLabel,
            onClick = { activeSheetName = SearchSheetMode.DIVISION.name },
            modifier = Modifier.weight(1f),
          )
          PillSelectorField(
            label = "জেলা",
            value = distLabel,
            onClick = { activeSheetName = SearchSheetMode.DISTRICT.name },
            modifier = Modifier.weight(1f),
          )
        }

        AnimatedVisibility(visible = upazilas.isNotEmpty()) {
          PillSelectorField(
            label = "উপজেলা / থানা",
            value = filter.selectedUpazila ?: stringResource(R.string.search_upazila_all),
            onClick = { activeSheetName = SearchSheetMode.UPAZILA.name },
          )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
          item {
            FilterChip(
              selected = filter.onlyWomenPrayer,
              onClick = viewModel::toggleWomen,
              shape = shapes.pill,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              label = { Text(stringResource(R.string.map_filter_women)) },
            )
          }
          item {
            FilterChip(
              selected = filter.onlyParking,
              onClick = viewModel::toggleParking,
              shape = shapes.pill,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              label = { Text(stringResource(R.string.map_filter_parking)) },
            )
          }
          item {
            FilterChip(
              selected = filter.onlyMusafir,
              onClick = viewModel::toggleMusafir,
              shape = shapes.pill,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              label = { Text(stringResource(R.string.map_filter_musafir)) },
            )
          }
          items(TrustBadge.entries, key = { it.name }) { badge ->
            FilterChip(
              selected = filter.selectedBadge == badge,
              onClick = {
                viewModel.selectBadge(if (filter.selectedBadge == badge) null else badge)
              },
              shape = shapes.pill,
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              label = { Text(trustBadgeLabel(badge)) },
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AnimatedNumericText(
            text = "${BanglaNumberFormatter.toBangla(results.size)}টি মসজিদ পাওয়া গেছে",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          filter.syncMessage?.let { msg ->
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = shapes.chipSmall,
            ) {
              Text(
                text = BanglaNumberFormatter.toBangla(msg),
                style = MaterialTheme.typography.labelMedium,
                modifier =
                  Modifier.padding(
                    horizontal = dimens.chipSmallPadH,
                    vertical = dimens.chipSmallPadV,
                  ),
              )
            }
          }
        }
      }

      when {
        filter.isSyncing && results.isEmpty() -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = dimens.screenPadding),
          ) {
            ShimmerMosqueList(count = 3)
          }
        }
        results.isEmpty() -> {
          val hasActiveFilter =
            filter.query.isNotBlank() ||
              filter.selectedDivisionCode != null ||
              filter.selectedDistrictCode != null ||
              filter.selectedBadge != null ||
              filter.onlyWomenPrayer ||
              filter.onlyParking ||
              filter.onlyMusafir
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AnimatedEmptyStateView(
              kind = EmptyIllustrationKind.SEARCH,
              icon = Icons.Default.Search,
              message = stringResource(R.string.empty_no_results),
              subtitle =
                if (hasActiveFilter) "অন্য কীওয়ার্ড লিখুন বা ফিল্টার রিসেট করে সব মসজিদ দেখুন।"
                else "জেলা সিলেক্ট করে সিঙ্ক আইকনে ট্যাপ করলে মসজিদের তালিকা ডাউনলোড হবে।",
              actionLabel = if (hasActiveFilter) "ফিল্টার রিসেট করুন" else null,
              onAction = if (hasActiveFilter) viewModel::clearFilters else null,
            )
          }
        }
        else -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
          ) {
            itemsIndexed(results, key = { _, m -> m.id }) { idx, m ->
              StaggeredAnimatedItem(index = idx) {
                MosqueSummaryCard(
                  mosque = m,
                  onClick = { onOpenMosqueDetail(m.id) },
                  onDirectionsClick = { openGoogleMapsDirections(context, m.lat, m.lng) },
                )
              }
            }
          }
        }
      }
    }
  }

  if (activeSheet != SearchSheetMode.NONE) {
    ModalBottomSheet(
      onDismissRequest = { activeSheetName = SearchSheetMode.NONE.name },
      shape = shapes.sheetTop,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(bottom = dimens.space3xl)) {
        val title =
          when (activeSheet) {
            SearchSheetMode.DIVISION -> "বিভাগ নির্বাচন করুন"
            SearchSheetMode.DISTRICT -> "জেলা নির্বাচন করুন"
            SearchSheetMode.UPAZILA -> "উপজেলা / থানা নির্বাচন করুন"
            SearchSheetMode.NONE -> ""
          }
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = dimens.space2xl, vertical = dimens.spaceMd),
        )
        LazyColumn(modifier = Modifier.height(dimens.sheetListHeight)) {
          when (activeSheet) {
            SearchSheetMode.DIVISION -> {
              item {
                SheetPickRow(
                  label = stringResource(R.string.search_division_all),
                  selected = filter.selectedDivisionCode == null,
                ) {
                  viewModel.selectDivision(null)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
              items(viewModel.divisions, key = { it.code }) { div ->
                SheetPickRow(
                  label = div.nameBn,
                  selected = filter.selectedDivisionCode == div.code,
                ) {
                  viewModel.selectDivision(div.code)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
            }
            SearchSheetMode.DISTRICT -> {
              item {
                SheetPickRow(
                  label = stringResource(R.string.search_district_all),
                  selected = filter.selectedDistrictCode == null,
                ) {
                  viewModel.selectDistrict(null)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
              items(districts, key = { it.code }) { d ->
                SheetPickRow(
                  label = "${d.nameBn} (${d.nameEn})",
                  selected = filter.selectedDistrictCode == d.code,
                ) {
                  viewModel.selectDistrict(d.code)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
            }
            SearchSheetMode.UPAZILA -> {
              item {
                SheetPickRow(
                  label = stringResource(R.string.search_upazila_all),
                  selected = filter.selectedUpazila == null,
                ) {
                  viewModel.selectUpazila(null)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
              items(upazilas, key = { it }) { u ->
                SheetPickRow(
                  label = u,
                  selected = filter.selectedUpazila == u,
                ) {
                  viewModel.selectUpazila(u)
                  activeSheetName = SearchSheetMode.NONE.name
                }
              }
            }
            SearchSheetMode.NONE -> {}
          }
        }
      }
    }
  }
}

@Composable
private fun SheetPickRow(label: String, selected: Boolean, onClick: () -> Unit) {
  val dimens = MasjidTheme.dimens
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
    if (selected) {
      Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
  }
}
