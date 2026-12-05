package com.abswer.mosquefinder.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.domain.model.SubmissionStatus
import com.abswer.mosquefinder.ui.components.AnimatedEmptyStateView
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.EmptyIllustrationKind
import com.abswer.mosquefinder.ui.components.ShimmerMosqueList
import com.abswer.mosquefinder.ui.components.StaggeredAnimatedItem
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.emeraldTopAppBarColors
import com.abswer.mosquefinder.ui.components.submissionStatusLabel
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySubmissionsScreen(
  viewModel: ProfileViewModel,
  onBack: () -> Unit,
  onEditSubmission: (String) -> Unit,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val submissions by viewModel.mySubmissions.collectAsStateWithLifecycle()
  val isLoading by viewModel.isLoadingSubmissions.collectAsStateWithLifecycle()
  val submissionsError by viewModel.submissionsError.collectAsStateWithLifecycle()
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
  val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.US) }

  LaunchedEffect(Unit) {
    viewModel.loadMySubmissions()
  }

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.submissions_title), fontWeight = FontWeight.Bold) },
        colors = emeraldTopAppBarColors(),
        scrollBehavior = scrollBehavior,
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
          }
        },
        actions = {
          IconButton(onClick = viewModel::loadMySubmissions) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.btn_refresh))
          }
        },
      )
    },
  ) { innerPadding ->
    when {
      isLoading -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding)
              .padding(dimens.screenPadding),
        ) {
          ShimmerMosqueList(count = 3)
        }
      }
      submissionsError != null -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedEmptyStateView(
            kind = EmptyIllustrationKind.SUBMISSIONS,
            icon = Icons.Default.ErrorOutline,
            message = submissionsError ?: "তালিকা লোড করা যায়নি।",
            actionLabel = stringResource(R.string.btn_retry),
            onAction = viewModel::loadMySubmissions,
          )
        }
      }
      submissions.isEmpty() -> {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedEmptyStateView(
            kind = EmptyIllustrationKind.SUBMISSIONS,
            icon = Icons.Default.History,
            message = stringResource(R.string.submissions_empty),
          )
        }
      }
      else -> {
        LazyColumn(
          modifier =
            Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(innerPadding),
          contentPadding = PaddingValues(dimens.screenPadding),
          verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
        ) {
          itemsIndexed(submissions, key = { _, item -> item.id }) { idx, item ->
            val (bg, fg) =
              when (item.status) {
                SubmissionStatus.APPROVED -> colors.badgeVerifiedBg to colors.badgeVerifiedFg
                SubmissionStatus.REJECTED -> colors.badgeReverifyBg to colors.badgeReverifyFg
                SubmissionStatus.NEEDS_REVISION -> colors.badgeApprovedBg to colors.badgeApprovedFg
                SubmissionStatus.PENDING -> colors.badgeCommunityBg to colors.badgeCommunityFg
              }

            StaggeredAnimatedItem(index = idx) {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = shapes.cardElevated,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = cardBorderStroke(),
              ) {
                Column(
                  modifier = Modifier.padding(dimens.cardPadding),
                  verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = item.detail.nameBn,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1f),
                    )
                    Surface(color = bg, shape = shapes.pill) {
                      Text(
                        text = submissionStatusLabel(item.status),
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        fontWeight = FontWeight.SemiBold,
                        modifier =
                          Modifier.padding(
                            horizontal = dimens.chipPadH - dimens.space2xs,
                            vertical = dimens.chipSmallPadV,
                          ),
                      )
                    }
                  }
                  Text(
                    text = item.detail.fullAddressBn(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (!item.targetMosqueId.isNullOrBlank()) {
                    Text(
                      text = "ধরন: বিদ্যমান মসজিদের তথ্য সংশোধন প্রস্তাব",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                  if (item.createdAtEpochMs > 0L) {
                    Text(
                      text = "জমার সময়: ${BanglaNumberFormatter.toBangla(dateFmt.format(Date(item.createdAtEpochMs)))}",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (item.reviewNote.isNotBlank()) {
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer,
                      shape = shapes.chip,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Text(
                        text = "মন্তব্য: ${item.reviewNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(dimens.spaceMd),
                      )
                    }
                  }
                  if (item.status == SubmissionStatus.NEEDS_REVISION) {
                    OutlinedButton(
                      onClick = { onEditSubmission(item.id) },
                      shape = shapes.buttonCompact,
                    ) {
                      Text(stringResource(R.string.submissions_edit_resubmit))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
