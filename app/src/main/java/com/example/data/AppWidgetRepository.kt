package com.example.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.ExternalWidgetAppGroup
import com.example.model.ExternalWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Manages the Android AppWidgetHost lifecycle, discovers installed third-party AppWidget providers,
 * renders preview bitmaps, and safely binds/releases widget IDs.
 */
class AppWidgetRepository(private val context: Context) {

  val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
  val appWidgetHost: AppWidgetHost = AppWidgetHost(context.applicationContext, HOST_ID)

  fun startListening() {
    runCatching { appWidgetHost.startListening() }
  }

  fun stopListening() {
    runCatching { appWidgetHost.stopListening() }
  }

  fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

  fun deleteWidgetId(appWidgetId: Int) {
    runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
  }

  fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? =
    runCatching { appWidgetManager.getAppWidgetInfo(appWidgetId) }.getOrNull()

  /**
   * Attempts silent binding. Returns true if already bound; false if the user must approve
   * via [createBindIntent].
   */
  fun tryBindWidget(appWidgetId: Int, provider: ComponentName): Boolean =
    runCatching {
      appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, provider)
    }.getOrDefault(false)

  fun createBindIntent(appWidgetId: Int, provider: ComponentName): Intent =
    Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle())
    }

  suspend fun loadInstalledProviderGroups(): List<ExternalWidgetAppGroup> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val rawProviders =
        runCatching { appWidgetManager.installedProviders }.getOrDefault(emptyList())
      if (rawProviders.isEmpty()) return@withContext emptyList()

      val appIconCache = HashMap<String, ImageBitmap?>()
      val appLabelCache = HashMap<String, String>()
      val grouped = LinkedHashMap<String, MutableList<ExternalWidgetProvider>>()

      for (info in rawProviders) {
        val component = info.provider ?: continue
        val pkg = component.packageName
        if (pkg.isBlank() || pkg == context.packageName) continue

        val appLabel =
          appLabelCache.getOrPut(pkg) {
            runCatching {
              val appInfo = pm.getApplicationInfo(pkg, 0)
              pm.getApplicationLabel(appInfo).toString().trim()
            }.getOrDefault(pkg)
          }
        val appIcon =
          appIconCache.getOrPut(pkg) {
            runCatching {
              val drawable = pm.getApplicationIcon(pkg)
              drawableToImageBitmap(drawable, sizePx = 96)
            }.getOrNull()
          }
        val widgetLabel =
          runCatching { info.loadLabel(pm).trim() }
            .getOrDefault("")
            .ifBlank { appLabel }

        val providerItem =
          ExternalWidgetProvider(
            component = component,
            info = info,
            packageName = pkg,
            appLabel = appLabel,
            widgetLabel = widgetLabel,
            appIcon = appIcon,
            minWidthDp = info.minWidth.coerceAtLeast(110),
            minHeightDp = info.minHeight.coerceAtLeast(72),
          )
        grouped.getOrPut(pkg) { ArrayList() }.add(providerItem)
      }

      grouped.entries
        .map { (pkg, list) ->
          ExternalWidgetAppGroup(
            packageName = pkg,
            appLabel = appLabelCache[pkg] ?: pkg,
            appIcon = appIconCache[pkg],
            providers = list.sortedBy { it.widgetLabel.lowercase() },
          )
        }
        .sortedBy { it.appLabel.lowercase() }
    }

  suspend fun loadPreviewBitmap(info: AppWidgetProviderInfo): ImageBitmap? =
    withContext(Dispatchers.IO) {
      val drawable =
        runCatching {
          info.loadPreviewImage(context, context.resources.displayMetrics.densityDpi)
        }.getOrNull()
          ?: runCatching {
            info.loadIcon(context, context.resources.displayMetrics.densityDpi)
          }.getOrNull()
      drawable?.let { drawableToImageBitmap(it, sizePx = 320, preserveAspect = true) }
    }

  private fun drawableToImageBitmap(
    drawable: Drawable,
    sizePx: Int,
    preserveAspect: Boolean = false,
  ): ImageBitmap? =
    runCatching {
      val rawW = drawable.intrinsicWidth.takeIf { it > 0 } ?: sizePx
      val rawH = drawable.intrinsicHeight.takeIf { it > 0 } ?: sizePx
      val (outW, outH) =
        if (preserveAspect) {
          val scale = (sizePx.toFloat() / maxOf(rawW, rawH).toFloat()).coerceAtMost(2.5f)
          (rawW * scale).toInt().coerceIn(48, 520) to (rawH * scale).toInt().coerceIn(48, 400)
        } else {
          sizePx to sizePx
        }
      val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bmp)
      drawable.setBounds(0, 0, canvas.width, canvas.height)
      drawable.draw(canvas)
      bmp.asImageBitmap()
    }.getOrNull()

  companion object {
    const val HOST_ID = 0x4D4F4E4F
  }
}
