package vyra.music.nikk21.echomusic

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import vyra.music.nikk21.MainActivity
import com.vyra.music.R
import vyra.music.nikk21.echomusic.updater.VyraUpdateConfig

object UpdateNotificationHelper {
  private const val CHANNEL_ID = "vyra_updates"
  private const val NOTIFICATION_ID = 1001

  fun showUpdateNotification(
    context: Context,
    versionName: String,
    downloadSize: String? = null,
  ) {
    val nm = context.getSystemService(NotificationManager::class.java) ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          "VYRA Update Center",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Notifies when a new VYRA Music release is published on GitHub"
        }
      nm.createNotificationChannel(channel)
    }

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(VyraUpdateConfig.EXTRA_OPEN_UPDATE_CENTER, true)
      }

    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    val pending = PendingIntent.getActivity(context, NOTIFICATION_ID, openIntent, flags)

    val detail =
      if (!downloadSize.isNullOrBlank() && downloadSize != "Unknown size") {
        "Version $versionName ($downloadSize) is ready to download."
      } else {
        "Version $versionName is ready in VYRA Update Center."
      }

    val notif =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_nobg)
        .setContentTitle("VYRA Update Available")
        .setContentText(detail)
        .setContentIntent(pending)
        .setAutoCancel(true)
        .build()

    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    ) {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
    }
  }
}
