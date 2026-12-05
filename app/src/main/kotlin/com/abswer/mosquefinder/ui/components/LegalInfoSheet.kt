package com.abswer.mosquefinder.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.theme.MasjidTheme

enum class LegalInfoTopic {
  TERMS_OF_SERVICE,
  ACCOUNT_DELETION,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalInfoBottomSheet(
  topic: LegalInfoTopic,
  onDismiss: () -> Unit,
  onRequestAccountDeletion: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes

  val privacyUrl = stringResource(R.string.url_privacy_policy)
  val deleteWebUrl = stringResource(R.string.url_delete_account)
  val supportEmail = stringResource(R.string.support_email)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    shape = shapes.sheetTop,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = dimens.space2xl, vertical = dimens.spaceMd)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
      ) {
        Surface(
          shape = shapes.chip,
          color =
            if (topic == LegalInfoTopic.ACCOUNT_DELETION) {
              MaterialTheme.colorScheme.errorContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
        ) {
          Icon(
            imageVector =
              if (topic == LegalInfoTopic.ACCOUNT_DELETION) {
                Icons.Default.DeleteForever
              } else {
                Icons.Default.Gavel
              },
            contentDescription = null,
            tint =
              if (topic == LegalInfoTopic.ACCOUNT_DELETION) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.primary
              },
            modifier = Modifier.padding(dimens.spaceLg).size(dimens.iconLg),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              stringResource(
                if (topic == LegalInfoTopic.TERMS_OF_SERVICE) {
                  R.string.legal_terms_title
                } else {
                  R.string.legal_delete_title
                },
              ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              stringResource(
                if (topic == LegalInfoTopic.TERMS_OF_SERVICE) {
                  R.string.legal_terms_subtitle
                } else {
                  R.string.legal_delete_subtitle
                },
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      when (topic) {
        LegalInfoTopic.TERMS_OF_SERVICE -> {
          val points = stringArrayResource(R.array.legal_terms_points)
          Surface(
            shape = shapes.cardCompact,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = cardBorderStroke(),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(dimens.cardPadding),
              verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
            ) {
              points.forEachIndexed { index, point ->
                Row(
                  horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = "${BanglaNumberFormatter.toBangla(index + 1)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldAccent,
                  )
                  Text(
                    text = point,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        LegalInfoTopic.ACCOUNT_DELETION -> {
          LegalInfoCard(
            title = stringResource(R.string.legal_delete_how_title),
            body = stringResource(R.string.legal_delete_how_body),
          )
          LegalInfoCard(
            title = stringResource(R.string.legal_delete_email_title),
            body = stringResource(R.string.legal_delete_email_body),
          )
          LegalInfoCard(
            title = stringResource(R.string.legal_delete_retained_title),
            body = stringResource(R.string.legal_delete_retained_body),
          )
          OutlinedButton(
            onClick = {
              val mailtoUri =
                "mailto:$supportEmail?subject=" +
                  Uri.encode("Account Deletion Request - Sunni Masjid Finder")
              openExternalUrl(context, mailtoUri)
            },
            shape = shapes.button,
            modifier = Modifier.fillMaxWidth().heightIn(min = dimens.buttonHeightCompact),
          ) {
            Icon(
              imageVector = Icons.Default.Email,
              contentDescription = null,
              modifier = Modifier.size(dimens.iconMd),
            )
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Text(
              text = stringResource(R.string.legal_email_support_btn),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (onRequestAccountDeletion != null) {
            Button(
              onClick = {
                onDismiss()
                onRequestAccountDeletion()
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.error,
                  contentColor = MaterialTheme.colorScheme.onError,
                ),
              shape = shapes.button,
              modifier = Modifier.fillMaxWidth().heightIn(min = dimens.buttonHeightCompact),
            ) {
              Icon(
                imageVector = Icons.Default.DeleteForever,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconMd),
              )
              Spacer(modifier = Modifier.width(dimens.spaceSm))
              Text(stringResource(R.string.legal_delete_now_btn))
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        OutlinedButton(
          onClick = {
            openExternalUrl(
              context,
              if (topic == LegalInfoTopic.ACCOUNT_DELETION) deleteWebUrl else privacyUrl,
            )
          },
          shape = shapes.button,
          modifier = Modifier.weight(1f).heightIn(min = dimens.buttonHeightCompact),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSm),
          )
          Spacer(modifier = Modifier.width(dimens.spaceXs))
          Text(
            text =
              stringResource(
                if (topic == LegalInfoTopic.ACCOUNT_DELETION) {
                  R.string.legal_open_online_btn
                } else {
                  R.string.legal_privacy_online_btn
                },
              ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Button(
          onClick = onDismiss,
          shape = shapes.button,
          modifier = Modifier.weight(1f).heightIn(min = dimens.buttonHeightCompact),
        ) {
          Text(
            text = stringResource(R.string.legal_got_it_btn),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(dimens.spaceSm))
    }
  }
}

@Composable
private fun LegalInfoCard(
  title: String,
  body: String,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Surface(
    shape = shapes.cardCompact,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = cardBorderStroke(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPadding),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
