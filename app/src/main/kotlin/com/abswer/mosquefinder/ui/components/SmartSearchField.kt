package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartSearchField(
  query: String,
  onQueryChange: (String) -> Unit,
  suggestions: List<String>,
  animatedPlaceholders: List<String>,
  onSuggestionSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion
  var hintIndex by remember { mutableIntStateOf(0) }
  var showSuggestions by remember { mutableStateOf(false) }

  LaunchedEffect(animatedPlaceholders) {
    if (animatedPlaceholders.size <= 1) return@LaunchedEffect
    while (true) {
      delay(motion.searchHintCycleMs)
      hintIndex = (hintIndex + 1) % animatedPlaceholders.size
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
  ) {
    OutlinedTextField(
      value = query,
      onValueChange = {
        onQueryChange(it)
        if (!showSuggestions) showSuggestions = true
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconMd),
              )
            }
          }
          IconButton(onClick = { showSuggestions = !showSuggestions }) {
            Icon(
              imageVector =
                if (showSuggestions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      },
      placeholder = {
        val currentHint = animatedPlaceholders.getOrElse(hintIndex) { "" }
        AnimatedContent(
          targetState = currentHint,
          transitionSpec = {
            (fadeIn(motion.tweenFast()) + slideInVertically { it / 2 }) togetherWith
              (fadeOut(motion.tweenFast()) + slideOutVertically { -it / 2 })
          },
          label = "smart_search_hint",
        ) { hint ->
          Text(
            text = hint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      },
      singleLine = true,
      shape = shapes.input,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MasjidTheme.colors.cardBorder,
        ),
      modifier = Modifier.fillMaxWidth(),
    )

    AnimatedVisibility(visible = showSuggestions && suggestions.isNotEmpty()) {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = shapes.cardCompact,
        border = cardBorderStroke(),
        shadowElevation = dimens.elevationLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(dimens.cardPaddingCompact),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MasjidTheme.colors.goldAccent,
              modifier = Modifier.size(dimens.iconSm),
            )
            Text(
              text = "দ্রুত খোঁজার প্রস্তাবনা",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            suggestions.forEach { item ->
              Surface(
                onClick = {
                  onSuggestionSelected(item)
                  showSuggestions = false
                },
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = shapes.pill,
              ) {
                Text(
                  text = item,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  fontWeight = FontWeight.Medium,
                  modifier =
                    Modifier.padding(
                      horizontal = dimens.chipPadH,
                      vertical = dimens.chipSmallPadV,
                    ),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SmartSearchTriggerBar(
  animatedPlaceholders: List<String>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion
  var hintIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(animatedPlaceholders) {
    if (animatedPlaceholders.size <= 1) return@LaunchedEffect
    while (true) {
      delay(motion.searchHintCycleMs)
      hintIndex = (hintIndex + 1) % animatedPlaceholders.size
    }
  }

  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surface,
    shape = shapes.pill,
    border = androidx.compose.foundation.BorderStroke(dimens.hairline, colors.cardBorder),
    shadowElevation = dimens.elevationFloating,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = dimens.spaceLg, vertical = dimens.spaceMd),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = dimens.spaceXs).size(dimens.iconMd),
      )
      Spacer(modifier = Modifier.width(dimens.spaceLg))
      val currentHint = animatedPlaceholders.getOrElse(hintIndex) { "" }
      AnimatedContent(
        targetState = currentHint,
        transitionSpec = {
          (fadeIn(motion.tweenFast()) + slideInVertically { it / 2 }) togetherWith
            (fadeOut(motion.tweenFast()) + slideOutVertically { -it / 2 })
        },
        label = "trigger_hint",
        modifier = Modifier.weight(1f),
      ) { hint ->
        Text(
          text = hint,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(dimens.spaceSm))
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = shapes.pill,
      ) {
        Row(
          modifier =
            Modifier.padding(
              horizontal = dimens.chipPadH,
              vertical = dimens.chipPadV,
            ),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs),
        ) {
          Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(dimens.iconXs),
          )
          Text(
            text = stringResource(R.string.search_filter_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
