package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.abswer.mosquefinder.ui.theme.MasjidTheme

@Composable
fun ContributionStreakCard(
  syncedDistrictCount: Int,
  approvedContributions: Int,
  totalContributions: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val colors = MasjidTheme.colors
  val motion = MasjidTheme.motion

  val score = approvedContributions * 3 + syncedDistrictCount + totalContributions
  val (rankTitle, nextMilestone) =
    when {
      score >= 25 -> "সুন্নি আলোকবর্তিকা" to 40
      score >= 12 -> "মসজিদ খাদেম" to 25
      score >= 4 -> "মহল্লার সাথী" to 12
      else -> "নতুন পথিক" to 4
    }
  val stageIndex =
    when {
      score >= 25 -> 3
      score >= 12 -> 2
      score >= 4 -> 1
      else -> 0
    }
  val progressTarget = (score.toFloat() / nextMilestone.toFloat()).coerceIn(0.10f, 1f)
  val animatedProgress by animateFloatAsState(
    targetValue = progressTarget,
    animationSpec = motion.floatSpringGentle(),
    label = "streak_progress",
  )

  Card(
    onClick = onClick,
    shape = shapes.cardElevated,
    colors = CardDefaults.cardColors(containerColor = colors.transparent),
    border = BorderStroke(dimens.hairline, colors.ctaSurfaceRim),
    elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationCard),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier =
        Modifier
          .background(Brush.horizontalGradient(listOf(colors.streakBgStart, colors.streakBgEnd)))
          .padding(dimens.cardPaddingCompact),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
          Box(
            modifier =
              Modifier
                .size(dimens.actionOrbSize)
                .clip(shapes.circle)
                .background(Brush.linearGradient(listOf(colors.ctaGoldStart, colors.ctaGoldEnd)))
                .border(dimens.hairline, colors.ctaGoldRim, shapes.circle),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.EmojiEvents,
              contentDescription = null,
              tint = colors.onCtaGold,
              modifier = Modifier.size(dimens.iconMd),
            )
          }
          Column {
            Text(
              text = "খেদমত পর্যায়: $rankTitle",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                BanglaNumberFormatter.toBangla(
                  "${syncedDistrictCount}টি জেলা সংরক্ষিত • ${approvedContributions}টি অনুমোদিত",
                ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Surface(
          color = colors.goldContainer,
          border = BorderStroke(dimens.hairline, colors.goldAccent.copy(alpha = 0.45f)),
          shape = shapes.pill,
        ) {
          Row(
            modifier =
              Modifier.padding(
                start = dimens.chipPadH,
                end = dimens.chipSmallPadH,
                top = dimens.chipSmallPadV,
                bottom = dimens.chipSmallPadV,
              ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.space2xs),
          ) {
            Text(
              text = BanglaNumberFormatter.toBangla("$score পয়েন্ট"),
              style = MaterialTheme.typography.labelMedium,
              color = colors.onGoldContainer,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = colors.onGoldContainer,
              modifier = Modifier.size(dimens.iconSm),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
      ) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(dimens.progressTrackHeight)
              .clip(shapes.pill)
              .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(animatedProgress)
                .height(dimens.progressTrackHeight)
                .clip(shapes.pill)
                .background(Brush.horizontalGradient(listOf(colors.ctaGoldStart, colors.ctaGoldEnd))),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs)) {
          repeat(4) { step ->
            val reached = step <= stageIndex
            Box(
              modifier =
                Modifier
                  .size(dimens.milestoneDotSize)
                  .clip(shapes.circle)
                  .background(
                    if (reached) colors.goldAccent
                    else MaterialTheme.colorScheme.surfaceVariant,
                  ),
            )
          }
        }
      }
    }
  }
}
