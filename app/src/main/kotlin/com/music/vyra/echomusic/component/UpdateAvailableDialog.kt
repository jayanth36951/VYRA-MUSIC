package vyra.music.nikk21.echomusic.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import vyra.music.nikk21.echomusic.updater.VyraReleaseInfo
import vyra.music.nikk21.ui.theme.LocalVyraThemeState

/**
 * In-app VYRA theme-aware dialog shown when a newer compatible GitHub Release is available.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateAvailableDialog(
  release: VyraReleaseInfo,
  onUpdateNow: () -> Unit,
  onViewReleaseNotes: () -> Unit,
  onLater: () -> Unit,
) {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val cardRadius = vyra.cornerRadiusDp.coerceIn(14f, 28f).dp
  val sections = release.notes.toSections()

  BasicAlertDialog(
    onDismissRequest = onLater,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
      shape = RoundedCornerShape(cardRadius),
      color = colors.surfaceContainerHigh,
      border =
        BorderStroke(
          1.dp,
          if (vyra.isTerminal) colors.primary.copy(alpha = 0.55f)
          else colors.outline.copy(alpha = 0.25f),
        ),
      tonalElevation = 0.dp,
      shadowElevation = 10.dp,
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header Badge & Title
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(colors.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.SystemUpdate,
              contentDescription = null,
              tint = colors.primary,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "VYRA UPDATE AVAILABLE",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = colors.primary,
            )
            Text(
              text = "A new version of VYRA Music is ready.",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Metadata Pills (Version, Date, Size)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.surfaceContainer,
          border = BorderStroke(0.8.dp, colors.outline.copy(alpha = 0.18f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text =
                buildString {
                  append("Version ${release.versionName}")
                  release.versionCode?.let { append(" (build $it)") }
                  if (release.isPrerelease) append(" · Beta")
                },
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = colors.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              if (release.formattedDate.isNotBlank()) {
                Text(
                  text = "Released ${release.formattedDate}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              Text(
                text = release.formattedSize,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colors.primary,
              )
            }
          }
        }

        // What's New preview
        if (sections.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
          ) {
            Column(
              modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "What's New",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
              )
              sections.take(3).forEach { (heading, items) ->
                Text(
                  text = heading,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onSurface,
                )
                items.take(4).forEach { item ->
                  Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        // Actions: Update Now, Release Notes, Later
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onUpdateNow,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(text = "Update Now", fontWeight = FontWeight.SemiBold)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onViewReleaseNotes,
              shape = CircleShape,
              modifier = Modifier.weight(1f),
            ) {
              Text(text = "Release Notes", maxLines = 1)
            }
            TextButton(
              onClick = onLater,
              shape = CircleShape,
              modifier = Modifier.weight(1f),
            ) {
              Text(text = "Later")
            }
          }
        }
      }
    }
  }
}
