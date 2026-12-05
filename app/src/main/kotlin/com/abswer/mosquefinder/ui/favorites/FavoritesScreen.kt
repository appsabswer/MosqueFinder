package com.abswer.mosquefinder.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.ui.components.AnimatedEmptyStateView
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.EmptyIllustrationKind
import com.abswer.mosquefinder.ui.components.MosqueSummaryCard
import com.abswer.mosquefinder.ui.components.StaggeredAnimatedItem
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.emeraldTopAppBarColors
import com.abswer.mosquefinder.ui.components.openGoogleMapsDirections
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FavoritesViewModel @Inject constructor(
  private val mosqueRepository: MosqueRepository,
) : ViewModel() {
  val favorites: StateFlow<List<MosqueSummary>> =
    mosqueRepository
      .observeFavoriteMosques()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun removeFavorite(mosqueId: String) {
    viewModelScope.launch {
      mosqueRepository.toggleFavorite(mosqueId, currentlyFavorite = true)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
  viewModel: FavoritesViewModel,
  onOpenMosqueDetail: (String) -> Unit,
  onExploreNearby: () -> Unit = {},
) {
  val context = LocalContext.current
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val favorites by viewModel.favorites.collectAsStateWithLifecycle()
  var statusChip by remember { mutableStateOf<AnimatedStatusChipData?>(null) }
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.favorites_title),
            fontWeight = FontWeight.Bold,
          )
        },
        colors = emeraldTopAppBarColors(),
        scrollBehavior = scrollBehavior,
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
      if (favorites.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedEmptyStateView(
            kind = EmptyIllustrationKind.FAVORITES,
            icon = Icons.Default.FavoriteBorder,
            message = stringResource(R.string.favorites_empty),
            actionLabel = stringResource(R.string.nearby_title),
            onAction = onExploreNearby,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(dimens.screenPadding),
          verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
        ) {
          itemsIndexed(favorites, key = { _, m -> m.id }) { idx, mosque ->
            val dismissState = rememberSwipeToDismissBoxState()
            LaunchedEffect(dismissState.currentValue) {
              if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                viewModel.removeFavorite(mosque.id)
                statusChip =
                  AnimatedStatusChipData(
                    message = "${mosque.nameBn} ফেভারিট থেকে সরানো হয়েছে",
                    tone = StatusChipTone.INFO,
                  )
              }
            }
            StaggeredAnimatedItem(index = idx) {
              SwipeToDismissBox(
                state = dismissState,
                enableDismissFromStartToEnd = false,
                backgroundContent = {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxSize()
                        .clip(shapes.card)
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = dimens.space2xl),
                    contentAlignment = Alignment.CenterEnd,
                  ) {
                    Icon(
                      imageVector = Icons.Default.DeleteOutline,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                },
              ) {
                MosqueSummaryCard(
                  mosque = mosque,
                  onClick = { onOpenMosqueDetail(mosque.id) },
                  onDirectionsClick = { openGoogleMapsDirections(context, mosque.lat, mosque.lng) },
                )
              }
            }
          }
        }
      }

      AnimatedStatusChipOverlay(
        chip = statusChip,
        onDismiss = { statusChip = null },
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }
  }
}
