@file:OptIn(ExperimentalMaterial3Api::class)

package vyra.music.nikk21.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.constants.AccountChannelHandleKey
import vyra.music.nikk21.constants.AccountEmailKey
import vyra.music.nikk21.constants.AccountNameKey
import vyra.music.nikk21.constants.SpotifyAccountAvatarUrlKey
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.utils.rememberPreference

@Composable
fun ProfileScreen(navController: NavController) {
  val context = LocalContext.current
  val vyraState = LocalVyraThemeState.current
  val corner = vyraState.cornerRadiusDp.dp
  val (accountName) = rememberPreference(AccountNameKey, "")
  val (accountEmail) = rememberPreference(AccountEmailKey, "")
  val (accountHandle) = rememberPreference(AccountChannelHandleKey, "")
  val (profilePicUrl) = rememberPreference(SpotifyAccountAvatarUrlKey, "")
  val appVersion = remember(context) {
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0" }
      .getOrDefault("1.0")
  }

  val displayName = accountName.takeIf { it.isNotBlank() } ?: "VYRA Listener"
  val displaySubtitle =
    accountEmail.takeIf { it.isNotBlank() }
      ?: accountHandle.takeIf { it.isNotBlank() }
      ?: "VYRA Music"

  Column(
    modifier = Modifier.fillMaxSize(),
  ) {
    TopAppBar(
      title = {
        Text(
          text = if (vyraState.isTerminal) "> PROFILE" else "Profile",
          fontWeight = FontWeight.Bold,
        )
      },
      actions = {
        IconButton(onClick = { navController.navigate("settings") }) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = "Settings",
          )
        }
      },
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = androidx.compose.ui.graphics.Color.Transparent,
        ),
    )

    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(
            LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal),
          ),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 8.dp,
          bottom = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding() + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Profile Header Card
      item {
        Surface(
          shape = RoundedCornerShape(corner),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(corner))
              .clickable { navController.navigate("settings/account") },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            if (profilePicUrl.isNotBlank()) {
              AsyncImage(
                model = profilePicUrl,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(62.dp).clip(CircleShape),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(62.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(
                        listOf(
                          MaterialTheme.colorScheme.primary,
                          MaterialTheme.colorScheme.secondary,
                        ),
                      ),
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Person,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(30.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = displaySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // 2x2 Quick Action Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ProfileQuickTile(
              icon = Icons.Rounded.BarChart,
              title = "Listening Insights",
              subtitle = "Your audio overview",
              modifier = Modifier.weight(1f),
              cornerRadius = corner,
              onClick = { navController.navigate("settings/listening_summary") },
            )
            ProfileQuickTile(
              icon = Icons.Rounded.History,
              title = "Music Stats",
              subtitle = "Top songs & artists",
              modifier = Modifier.weight(1f),
              cornerRadius = corner,
              onClick = { navController.navigate("stats") },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ProfileQuickTile(
              icon = Icons.Rounded.Backup,
              title = "Backup & Restore",
              subtitle = "Sync & local export",
              modifier = Modifier.weight(1f),
              cornerRadius = corner,
              onClick = { navController.navigate("settings/backup_restore") },
            )
            ProfileQuickTile(
              icon = Icons.Rounded.Palette,
              title = "Theme Studio",
              subtitle = "${vyraState.preset.name}",
              modifier = Modifier.weight(1f),
              cornerRadius = corner,
              onClick = { navController.navigate("settings/appearance/theme") },
            )
          }
        }
      }

      // Settings & Application Links
      item {
        Surface(
          shape = RoundedCornerShape(corner),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column {
            ProfileMenuRow(
              icon = Icons.Rounded.Tune,
              title = "App Preferences",
              subtitle = "Audio, appearance, lyrics & AI",
              onClick = { navController.navigate("settings") },
            )
            ProfileRowDivider()
            ProfileMenuRow(
              icon = Icons.Rounded.Info,
              title = "About VYRA",
              subtitle = "Version $appVersion",
              onClick = { navController.navigate("settings/about") },
            )
            ProfileRowDivider()
            ProfileMenuRow(
              icon = Icons.Rounded.Security,
              title = "Privacy",
              subtitle = "History, cache & permissions",
              onClick = { navController.navigate("settings/privacy") },
            )
            ProfileRowDivider()
            ProfileMenuRow(
              icon = Icons.Rounded.Description,
              title = "Spotify Integration",
              subtitle = "Connect or manage Spotify account",
              onClick = { navController.navigate("settings/spotify_import") },
            )
            ProfileRowDivider()
            ProfileMenuRow(
              icon = Icons.Rounded.SystemUpdate,
              title = "Check for Updates",
              subtitle = "VYRA Music releases",
              onClick = { navController.navigate("settings/update") },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileQuickTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  cornerRadius: androidx.compose.ui.unit.Dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  vyra.music.nikk21.ui.component.VyraThemedCard(
    modifier = modifier,
    shape = RoundedCornerShape(cornerRadius),
    onClick = onClick,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(19.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ProfileRowDivider() {
  HorizontalDivider(
    modifier = Modifier.padding(start = 66.dp, end = 16.dp),
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}
