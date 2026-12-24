package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.ActiveMediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Opt-in NotificationListenerService that provides:
 * 1) Real-time notification badge counts per package for Home, Dock, Folder, and Drawer icons.
 * 2) Active MediaSession track title, artist, album art, and transport controls for Music widgets.
 *
 * Strictly zero network or persistence of notification text content — only package counts and
 * the currently active media playback metadata are held in memory.
 */
class MonoNotificationListenerService : NotificationListenerService() {

  private var mediaSessionManager: MediaSessionManager? = null
  private var activeController: MediaController? = null

  private val sessionsListener =
    MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
      bindBestController(controllers.orEmpty())
    }

  private val controllerCallback =
    object : MediaController.Callback() {
      override fun onPlaybackStateChanged(state: PlaybackState?) {
        publishMediaState(activeController)
      }

      override fun onMetadataChanged(metadata: MediaMetadata?) {
        publishMediaState(activeController)
      }

      override fun onSessionDestroyed() {
        refreshActiveSessions()
      }
    }

  override fun onListenerConnected() {
    super.onListenerConnected()
    instance = this
    recomputeNotificationCounts()
    runCatching {
      val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
      mediaSessionManager = mgr
      val component = ComponentName(this, MonoNotificationListenerService::class.java)
      mgr?.addOnActiveSessionsChangedListener(sessionsListener, component)
      bindBestController(mgr?.getActiveSessions(component).orEmpty())
    }
  }

  override fun onListenerDisconnected() {
    detachController()
    runCatching {
      mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
    }
    mediaSessionManager = null
    if (instance === this) instance = null
    _notificationCounts.value = emptyMap()
    _activeMedia.value = ActiveMediaState()
    super.onListenerDisconnected()
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    recomputeNotificationCounts()
  }

  override fun onNotificationRemoved(sbn: StatusBarNotification?) {
    recomputeNotificationCounts()
  }

  private fun recomputeNotificationCounts() {
    val active = runCatching { activeNotifications }.getOrNull() ?: return
    val counts = HashMap<String, Int>()
    for (sbn in active) {
      val pkg = sbn.packageName ?: continue
      if (pkg == packageName) continue
      val n = sbn.notification ?: continue
      val isGroupSummary = (n.flags and Notification.FLAG_GROUP_SUMMARY) != 0
      val isOngoing = sbn.isOngoing || (n.flags and Notification.FLAG_ONGOING_EVENT) != 0
      if (isGroupSummary || isOngoing) continue
      val num = n.number.takeIf { it > 1 } ?: 1
      counts[pkg] = (counts[pkg] ?: 0) + num
    }
    _notificationCounts.value = counts
  }

  private fun refreshActiveSessions() {
    val mgr = mediaSessionManager ?: return
    val component = ComponentName(this, MonoNotificationListenerService::class.java)
    runCatching { bindBestController(mgr.getActiveSessions(component).orEmpty()) }
  }

  private fun bindBestController(controllers: List<MediaController>) {
    val best =
      controllers.firstOrNull {
        it.playbackState?.state == PlaybackState.STATE_PLAYING
      } ?: controllers.firstOrNull()

    if (best?.sessionToken != activeController?.sessionToken) {
      detachController()
      activeController = best
      best?.registerCallback(controllerCallback)
    }
    publishMediaState(activeController)
  }

  private fun detachController() {
    runCatching { activeController?.unregisterCallback(controllerCallback) }
    activeController = null
  }

  private fun publishMediaState(controller: MediaController?) {
    if (controller == null) {
      _activeMedia.value = ActiveMediaState()
      return
    }
    val meta = controller.metadata
    val playback = controller.playbackState
    val title =
      meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
        ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        ?: ""
    val artist =
      meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
        ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
        ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
        ?: ""
    val rawArt: Bitmap? =
      meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
    val scaledArt =
      rawArt?.let { bmp ->
        runCatching {
          val maxSide = 220
          val w = bmp.width.coerceAtLeast(1)
          val h = bmp.height.coerceAtLeast(1)
          val scale = (maxSide.toFloat() / maxOf(w, h).toFloat()).coerceAtMost(1f)
          val scaled =
            if (scale < 1f) Bitmap.createScaledBitmap(bmp, (w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1), true)
            else bmp
          scaled.asImageBitmap()
        }.getOrNull()
      }
    val isPlaying = playback?.state == PlaybackState.STATE_PLAYING
    _activeMedia.value =
      ActiveMediaState(
        hasSession = title.isNotBlank() || isPlaying,
        title = title.trim(),
        artist = artist.trim(),
        packageName = controller.packageName.orEmpty(),
        isPlaying = isPlaying,
        albumArt = scaledArt,
      )
  }

  companion object {
    @Volatile
    private var instance: MonoNotificationListenerService? = null

    private val _notificationCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val notificationCounts: StateFlow<Map<String, Int>> = _notificationCounts.asStateFlow()

    private val _activeMedia = MutableStateFlow(ActiveMediaState())
    val activeMedia: StateFlow<ActiveMediaState> = _activeMedia.asStateFlow()

    fun isEnabled(context: Context): Boolean {
      val flat =
        Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
          .orEmpty()
      val component = ComponentName(context, MonoNotificationListenerService::class.java)
      return flat.contains(component.flattenToString()) ||
        flat.contains(component.flattenToShortString())
    }

    fun createSettingsIntent(): Intent =
      Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }

    fun togglePlayPause(): Boolean {
      val ctrl = instance?.activeController ?: return false
      val playing = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
      return runCatching {
        if (playing) ctrl.transportControls.pause() else ctrl.transportControls.play()
        true
      }.getOrDefault(false)
    }

    fun skipToNext(): Boolean {
      val ctrl = instance?.activeController ?: return false
      return runCatching {
        ctrl.transportControls.skipToNext()
        true
      }.getOrDefault(false)
    }

    fun skipToPrevious(): Boolean {
      val ctrl = instance?.activeController ?: return false
      return runCatching {
        ctrl.transportControls.skipToPrevious()
        true
      }.getOrDefault(false)
    }
  }
}
