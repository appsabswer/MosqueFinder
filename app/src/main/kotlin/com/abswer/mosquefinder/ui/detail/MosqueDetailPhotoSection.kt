package com.abswer.mosquefinder.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.theme.MasjidTheme

/**
 * Large showcase mosque photo positioned at the top of the detail screen.
 */
@Composable
internal fun MosqueDetailTopPhotoShowcase(
  mosqueName: String,
  hasPhotoUrl: Boolean,
  photoBitmap: ImageBitmap?,
  isPhotoLoading: Boolean,
  photoLoadedAttempted: Boolean,
  onRetryOrLoad: () -> Unit,
  onOpenFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val colors = MasjidTheme.colors

  AnimatedContent(
    targetState = photoBitmap,
    label = "detail_top_photo",
    modifier = modifier.fillMaxWidth(),
  ) { bmp ->
    when {
      bmp != null -> {
        Surface(
          shape = shapes.cardLarge,
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(dimens.stroke, MaterialTheme.colorScheme.outlineVariant),
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(shapes.cardLarge)
              .clickable(onClick = onOpenFullscreen),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(dimens.photoHeroHeight)) {
            Image(
              bitmap = bmp,
              contentDescription = mosqueName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .height(dimens.photoHeroScrimHeight)
                  .background(
                    Brush.verticalGradient(
                      listOf(colors.transparent, colors.statusScrimStart.copy(alpha = 0.72f)),
                    ),
                  ),
            )
            Surface(
              color = colors.statusScrimStart.copy(alpha = 0.68f),
              shape = shapes.pill,
              modifier = Modifier.align(Alignment.BottomEnd).padding(dimens.spaceMd),
            ) {
              Row(
                modifier =
                  Modifier.padding(
                    horizontal = dimens.chipPadH,
                    vertical = dimens.space2xs,
                  ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.space2xs),
              ) {
                Icon(
                  imageVector = Icons.Default.ZoomIn,
                  contentDescription = null,
                  tint = colors.onHero,
                  modifier = Modifier.size(dimens.iconSm),
                )
                Text(
                  text = "বড় করে দেখুন",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.onHero,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      isPhotoLoading -> {
        Surface(
          shape = shapes.cardLarge,
          color = colors.shimmerBase,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(dimens.photoHeroHeight)
                .background(
                  Brush.horizontalGradient(
                    listOf(colors.shimmerBase, colors.shimmerHighlight, colors.shimmerBase),
                  ),
                ),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(dimens.iconSm),
                strokeWidth = dimens.stroke,
              )
              Text(
                text =
                  if (hasPhotoUrl) "ছবি GitHub থেকে লোড হচ্ছে…"
                  else stringResource(R.string.loading_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      else -> {
        Surface(
          shape = shapes.card,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(dimens.stroke, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            Text(
              text =
                when {
                  photoLoadedAttempted -> "ছবিটি লোড করা যায়নি। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
                  hasPhotoUrl -> "মসজিদের ছবি দেখতে নিচের বাটনে ট্যাপ করুন।"
                  else -> stringResource(R.string.detail_photo_quota_hint)
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = onRetryOrLoad,
              shape = shapes.buttonCompact,
            ) {
              Icon(Icons.Default.PhotoLibrary, contentDescription = null)
              Spacer(modifier = Modifier.width(dimens.spaceMd))
              Text(
                if (photoLoadedAttempted) stringResource(R.string.btn_retry)
                else stringResource(R.string.btn_view_photo),
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Full-screen fit viewer for inspecting the mosque photo without cropping.
 */
@Composable
internal fun MosquePhotoLightboxDialog(
  mosqueName: String,
  photoBitmap: ImageBitmap,
  onDismiss: () -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val colors = MasjidTheme.colors

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.94f))
          .clickable(onClick = onDismiss),
    ) {
      Image(
        bitmap = photoBitmap,
        contentDescription = mosqueName,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize().padding(dimens.spaceMd),
      )
      Surface(
        color = colors.onHeroSurface,
        shape = shapes.circle,
        modifier = Modifier.align(Alignment.TopEnd).padding(dimens.cardPadding),
      ) {
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(R.string.btn_cancel),
            tint = colors.onHero,
          )
        }
      }
      Surface(
        color = colors.statusScrimStart.copy(alpha = 0.78f),
        shape = shapes.pill,
        modifier = Modifier.align(Alignment.BottomCenter).padding(dimens.cardPadding),
      ) {
        Text(
          text = mosqueName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = colors.onHero,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier.padding(
              horizontal = dimens.cardPadding,
              vertical = dimens.spaceSm,
            ),
        )
      }
    }
  }
}
