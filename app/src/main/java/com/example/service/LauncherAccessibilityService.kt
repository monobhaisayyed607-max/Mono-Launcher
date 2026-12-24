package com.example.service

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

/**
 * Minimal, privacy-preserving AccessibilityService used strictly to execute user-configured
 * Mono Launcher system gestures (Lock Screen, Expand Notifications, Recent Apps).
 *
 * It subscribes to zero accessibility events and cannot read window content.
 */
class LauncherAccessibilityService : AccessibilityService() {

  override fun onServiceConnected() {
    super.onServiceConnected()
    activeInstance = this
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    // Intentionally empty: zero event subscription and no content inspection.
  }

  override fun onInterrupt() {
    // No continuous feedback to interrupt.
  }

  override fun onUnbind(intent: Intent?): Boolean {
    if (activeInstance === this) {
      activeInstance = null
    }
    return super.onUnbind(intent)
  }

  override fun onDestroy() {
    if (activeInstance === this) {
      activeInstance = null
    }
    super.onDestroy()
  }

  companion object {
    @Volatile
    private var activeInstance: LauncherAccessibilityService? = null

    fun isServiceEnabled(context: Context): Boolean {
      if (activeInstance != null) return true
      return runCatching {
        val enabled =
          Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
          ) ?: return false
        val expected = ComponentName(context, LauncherAccessibilityService::class.java).flattenToString()
        val expectedShort = ComponentName(context, LauncherAccessibilityService::class.java).flattenToShortString()
        enabled.split(':').any { entry ->
          entry.equals(expected, ignoreCase = true) || entry.equals(expectedShort, ignoreCase = true)
        }
      }.getOrDefault(false)
    }

    fun lockScreen(): Boolean {
      val service = activeInstance ?: return false
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        runCatching { service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) }.getOrDefault(false)
      } else {
        false
      }
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    fun expandNotifications(context: Context): Boolean {
      val service = activeInstance
      if (service != null) {
        val handled =
          runCatching { service.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) }
            .getOrDefault(false)
        if (handled) return true
      }
      // Best-effort fallback for devices where StatusBarManager reflection is permitted.
      return runCatching {
        val statusBarService = context.getSystemService("statusbar") ?: return false
        val statusBarClass = Class.forName("android.app.StatusBarManager")
        val expandMethod = statusBarClass.getMethod("expandNotificationsPanel")
        expandMethod.invoke(statusBarService)
        true
      }.getOrDefault(false)
    }

    fun openRecents(): Boolean {
      val service = activeInstance ?: return false
      return runCatching { service.performGlobalAction(GLOBAL_ACTION_RECENTS) }.getOrDefault(false)
    }

    fun createAccessibilitySettingsIntent(): Intent =
      Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
  }
}
