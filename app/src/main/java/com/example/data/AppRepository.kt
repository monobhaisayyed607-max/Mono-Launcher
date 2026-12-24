package com.example.data

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppEntry
import com.example.model.AppLibraryCategory
import com.example.model.MonoCompanionApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Indexes launchable installed applications, caches crisp low-memory icon bitmaps, and handles
 * Android system launcher intents safely without ever crashing on missing target apps.
 */
class AppRepository(private val context: Context) {

  private val iconCache = mutableMapOf<String, ImageBitmap>()
  private val pm: PackageManager
    get() = context.packageManager

  suspend fun loadLaunchableApps(forceRefreshIcons: Boolean = false): List<AppEntry> =
    withContext(Dispatchers.IO) {
      if (forceRefreshIcons) {
        iconCache.clear()
      }
      val selfPackage = context.packageName
      val mainIntent =
        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolved: List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(
            mainIntent,
            PackageManager.ResolveInfoFlags.of(0L),
          )
        } else {
          @Suppress("DEPRECATION")
          pm.queryIntentActivities(mainIntent, 0)
        }

      val seenPackages = HashSet<String>()
      val seenPackageLabels = HashSet<String>()
      val seenLabels = HashSet<String>()

      val sortedResolved =
        resolved.sortedBy { info ->
          val pkg = info.activityInfo?.packageName.orEmpty().lowercase()
          val flags = info.activityInfo?.applicationInfo?.flags ?: 0
          val isSystem = (flags and ApplicationInfo.FLAG_SYSTEM) != 0
          val isUpdated = (flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
          when {
            pkg.startsWith("com.google.android.") -> 0
            !isSystem -> 1
            isUpdated -> 2
            else -> 3
          }
        }

      val apps =
        sortedResolved
          .mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val packageName = activityInfo.packageName ?: return@mapNotNull null
            if (packageName == selfPackage || packageName in seenPackages) {
              return@mapNotNull null
            }

            val label =
              info.loadLabel(pm).toString().trim().ifEmpty {
                activityInfo.applicationInfo?.loadLabel(pm)?.toString().orEmpty().ifEmpty {
                  packageName
                }
              }
            val normalizedLabel = normalizeAppLabel(label)
            val pkgLabelKey = "$packageName::$normalizedLabel"
            if (normalizedLabel.isNotEmpty() &&
              (pkgLabelKey in seenPackageLabels || normalizedLabel in seenLabels)
            ) {
              return@mapNotNull null
            }
            seenPackages.add(packageName)
            seenPackageLabels.add(pkgLabelKey)
            if (normalizedLabel.isNotEmpty()) {
              seenLabels.add(normalizedLabel)
            }

            val appInfo = activityInfo.applicationInfo
            val flags = appInfo?.flags ?: 0
            val isSystem = (flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val canUninstall = !isSystem || isUpdatedSystem
            val cacheKey = "sq3_$packageName/${activityInfo.name}"
            val icon =
              iconCache[cacheKey]
                ?: run {
                  val drawable =
                    runCatching { info.loadIcon(pm) }.getOrNull() ?: pm.defaultActivityIcon
                  drawableToNormalizedBitmap(drawable, ICON_CACHE_SIZE_PX).also {
                    iconCache[cacheKey] = it
                  }
                }

            val appCategory =
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appInfo?.category ?: -1
              } else {
                -1
              }

            AppEntry(
              packageName = packageName,
              activityName = activityInfo.name,
              label = label,
              searchKey = normalizedLabel,
              icon = icon,
              isSystemApp = isSystem,
              canUninstall = canUninstall,
              appCategory = appCategory,
            )
          }
          .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })

      // Prune stale cached icons so uninstalled apps never linger in memory.
      val validKeys = apps.mapTo(HashSet()) { "sq3_${it.packageName}/${it.activityName}" }
      iconCache.keys.retainAll(validKeys)
      apps
    }

  /**
   * Deterministically categorizes installed apps on-device into the 6 App Library cards:
   * Recent, Social, Entertainment, Games, Utilities, and Productivity.
   */
  fun categorizeForAppLibrary(
    allApps: List<AppEntry>,
    recentApps: List<AppEntry>,
  ): List<AppLibraryCategory> {
    val dedupedAll = deduplicateApps(allApps)
    val dedupedRecent = deduplicateApps(recentApps)
    val social = mutableListOf<AppEntry>()
    val entertainment = mutableListOf<AppEntry>()
    val games = mutableListOf<AppEntry>()
    val utilities = mutableListOf<AppEntry>()
    val productivity = mutableListOf<AppEntry>()

    for (app in dedupedAll) {
      val pkg = app.packageName.lowercase()
      val lbl = app.searchKey
      val bucket =
        when {
          isGameApp(app.appCategory, pkg, lbl) -> games
          isSocialApp(app.appCategory, pkg, lbl) -> social
          isEntertainmentApp(app.appCategory, pkg, lbl) -> entertainment
          isProductivityApp(app.appCategory, pkg, lbl) -> productivity
          isUtilityApp(pkg, lbl) -> utilities
          else -> utilities
        }
      bucket.add(app)
    }

    return listOf(
      AppLibraryCategory("Recent", dedupedRecent.ifEmpty { dedupedAll.take(8) }),
      AppLibraryCategory("Social", deduplicateApps(social)),
      AppLibraryCategory("Entertainment", deduplicateApps(entertainment)),
      AppLibraryCategory("Games", deduplicateApps(games)),
      AppLibraryCategory("Utilities", deduplicateApps(utilities)),
      AppLibraryCategory("Productivity", deduplicateApps(productivity)),
    ).filter { it.apps.isNotEmpty() }
  }

  private fun deduplicateApps(apps: List<AppEntry>): List<AppEntry> {
    val seenPackages = HashSet<String>()
    val seenLabels = HashSet<String>()
    return apps.filter { app ->
      val key = normalizeAppLabel(app.searchKey.ifBlank { app.label })
      seenPackages.add(app.packageName) && (key.isEmpty() || seenLabels.add(key))
    }
  }

  private fun normalizeAppLabel(raw: String): String =
    raw
      .replace(Regex("[\\u200B-\\u200D\\uFEFF\\u00A0]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
      .lowercase()

  private fun isGameApp(category: Int, pkg: String, lbl: String): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && category == ApplicationInfo.CATEGORY_GAME) {
      return true
    }
    return listOf("game", "craft", "clash", "pubg", "bgmi", "chess", "puzzle", "race", "runner", "ludo", "candy", "playgames")
      .any { pkg.contains(it) || lbl.contains(it) }
  }

  private fun isSocialApp(category: Int, pkg: String, lbl: String): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && category == ApplicationInfo.CATEGORY_SOCIAL) {
      return true
    }
    return listOf(
      "whatsapp", "instagram", "facebook", "snapchat", "telegram", "twitter", "x.", "discord",
      "reddit", "messenger", "messaging", "mms", "dialer", "phone", "contacts", "signal", "viber",
      "threads", "linkedin", "chat", "sms", "call",
    ).any { pkg.contains(it) || lbl.contains(it) }
  }

  private fun isEntertainmentApp(category: Int, pkg: String, lbl: String): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      (category == ApplicationInfo.CATEGORY_VIDEO ||
        category == ApplicationInfo.CATEGORY_AUDIO ||
        category == ApplicationInfo.CATEGORY_IMAGE)
    ) {
      return true
    }
    return listOf(
      "youtube", "netflix", "spotify", "music", "video", "gallery", "photos", "camera", "hotstar",
      "prime", "disney", "podcast", "radio", "soundcloud", "vlc", "mxplayer", "media", "cinema",
      "tv", "stream", "player", "recorder",
    ).any { pkg.contains(it) || lbl.contains(it) }
  }

  private fun isProductivityApp(category: Int, pkg: String, lbl: String): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      (category == ApplicationInfo.CATEGORY_PRODUCTIVITY ||
        category == ApplicationInfo.CATEGORY_NEWS ||
        category == ApplicationInfo.CATEGORY_MAPS)
    ) {
      return true
    }
    return listOf(
      "mail", "gmail", "outlook", "calendar", "drive", "docs", "sheets", "slides", "notes", "keep",
      "notion", "office", "word", "excel", "pdf", "chrome", "browser", "firefox", "brave", "edge",
      "maps", "translate", "tasks", "todo", "zoom", "meet", "teams", "slack", "news", "weather",
    ).any { pkg.contains(it) || lbl.contains(it) }
  }

  private fun isUtilityApp(pkg: String, lbl: String): Boolean =
    listOf(
      "settings", "calculator", "clock", "alarm", "files", "filemanager", "store", "vending",
      "compass", "flashlight", "security", "cleaner", "download", "backup", "wallet", "pay",
      "bank", "upi", "theme", "scanner", "sim", "toolkit", "repair",
    ).any { pkg.contains(it) || lbl.contains(it) }

  /** Selects up to 5 default dock apps from installed packages: Phone, Contacts, Messages, Chrome/Browser, Camera. */
  fun pickDefaultDockPackages(allApps: List<AppEntry>): List<String> {
    val installedByPackage = allApps.associateBy { it.packageName }
    val selected = LinkedHashSet<String>()

    // 1. Phone / Dialer
    findFirstPackage(
      installedByPackage,
      listOf(
        "com.google.android.dialer",
        "com.android.dialer",
        "com.samsung.android.dialer",
        "com.oneplus.dialer",
      ),
      labelKeywords = listOf("phone", "dialer"),
    )?.let(selected::add)

    // 2. Contacts
    findFirstPackage(
      installedByPackage,
      listOf(
        "com.google.android.contacts",
        "com.android.contacts",
        "com.samsung.android.app.contacts",
      ),
      labelKeywords = listOf("contacts"),
    )?.let(selected::add)

    // 3. Messages
    findFirstPackage(
      installedByPackage,
      listOf(
        "com.google.android.apps.messaging",
        "com.android.mms",
        "com.samsung.android.messaging",
      ),
      labelKeywords = listOf("messages", "messaging", "sms"),
    )?.let(selected::add)

    // 4. Chrome / Browser
    findFirstPackage(
      installedByPackage,
      listOf(
        "com.android.chrome",
        "com.google.android.apps.chrome",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "com.brave.browser",
      ),
      labelKeywords = listOf("chrome", "browser"),
    )?.let(selected::add)

    // 5. Camera
    findFirstPackage(
      installedByPackage,
      listOf(
        "com.google.android.GoogleCamera",
        "com.android.camera2",
        "com.android.camera",
        "com.sec.android.app.camera",
        "com.oneplus.camera",
      ),
      labelKeywords = listOf("camera"),
    )?.let(selected::add)

    // Fill any remaining dock slots up to 5 with the first available installed apps.
    if (selected.size < MonoCompanionApps.MAX_DOCK_ITEMS) {
      for (app in allApps) {
        if (selected.size >= MonoCompanionApps.MAX_DOCK_ITEMS) break
        selected.add(app.packageName)
      }
    }

    return selected.take(MonoCompanionApps.MAX_DOCK_ITEMS)
  }

  /**
   * Detects installed Google apps automatically via PackageManager for the default 3×3 "Google"
   * Liquid Glass folder (Google, Gmail, Maps, YouTube, Meet, Photos, Calendar, Gemini, Contacts).
   */
  fun pickDefaultGoogleFolderPackages(allApps: List<AppEntry>): List<String> {
    if (allApps.isEmpty()) return emptyList()
    val installedByPackage = allApps.associateBy { it.packageName }
    val selected = LinkedHashSet<String>()
    for (spec in com.example.ui.components.GoogleSuiteCatalog) {
      findFirstPackage(installedByPackage, spec.allPackages, spec.keywords)?.let(selected::add)
      if (selected.size >= 9) break
    }
    return selected.take(9)
  }

  /**
   * Selects ONLY the 4 essential default apps for Page 1 left-side 2×2 block alongside the large
   * 2×2 "Google" folder: Clock, Settings, Albums (Photos/Gallery), and Play Store.
   * Never adds loose Google extras (Gmail, Maps, YouTube, Calendar, Drive, Files, YT Music)
   * or test/system utilities (MTaaS Tools, Safety).
   */
  fun pickDefaultHomePackages(
    allApps: List<AppEntry>,
    dockPackages: Collection<String>,
    maxCount: Int = DEFAULT_ESSENTIAL_HOME_COUNT,
  ): List<String> =
    pickEssentialLeftHomeApps(
      allApps = allApps,
      dockPackages = dockPackages,
      maxCount = maxCount,
    ).map { it.packageName }

  private fun findFirstPackage(
    installedByPackage: Map<String, AppEntry>,
    candidates: List<String>,
    labelKeywords: List<String>,
  ): String? {
    candidates.firstOrNull { it in installedByPackage }?.let { return it }
    return installedByPackage.values
      .firstOrNull { app -> labelKeywords.any { kw -> app.searchKey == kw || app.searchKey.startsWith(kw) } }
      ?.packageName
  }

  fun isDefaultLauncher(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      }
    }
    val homeIntent =
      Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
    val resolveInfo =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.resolveActivity(
          homeIntent,
          PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
        )
      } else {
        @Suppress("DEPRECATION")
        pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
      }
    return resolveInfo?.activityInfo?.packageName == context.packageName
  }

  fun createDefaultLauncherIntent(): Intent {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      if (roleManager != null &&
        roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
        !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
      ) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
      }
    }
    return Intent(Settings.ACTION_HOME_SETTINGS)
  }

  fun createFallbackHomeSettingsIntent(): Intent =
    Intent(Settings.ACTION_HOME_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

  fun openSystemWallpaperPicker(): Boolean {
    val chooser =
      Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Choose Wallpaper").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(chooser)
  }

  fun launchApp(entry: AppEntry): Boolean {
    val explicitIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
        component = ComponentName(entry.packageName, entry.activityName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
      }
    if (safeStartActivity(explicitIntent)) return true

    val fallback = pm.getLaunchIntentForPackage(entry.packageName) ?: return false
    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return safeStartActivity(fallback)
  }

  fun openAppInfo(packageName: String): Boolean {
    val intent =
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(intent)
  }

  fun requestUninstall(packageName: String): Boolean {
    val intent =
      Intent(Intent.ACTION_DELETE).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(intent)
  }

  fun searchWeb(query: String): Boolean {
    val encoded = Uri.encode(query.trim())
    val browserIntent =
      Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(browserIntent)
  }

  fun isMusicPlaying(): Boolean =
    runCatching {
      val audioManager = context.getSystemService(AudioManager::class.java)
      audioManager?.isMusicActive == true
    }.getOrDefault(false)

  fun toggleMediaPlayPause(): Boolean =
    runCatching {
      val audioManager = context.getSystemService(AudioManager::class.java) ?: return false
      val down = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
      val up = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
      audioManager.dispatchMediaKeyEvent(down)
      audioManager.dispatchMediaKeyEvent(up)
      true
    }.getOrDefault(false)

  fun openCamera(): Boolean {
    val cameraIntent =
      Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (safeStartActivity(cameraIntent)) return true

    val fallbackCamera =
      Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(fallbackCamera)
  }

  fun openCompanionAppOrStore(packageName: String): Boolean {
    val launchIntent = pm.getLaunchIntentForPackage(packageName)
    if (launchIntent != null) {
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      if (safeStartActivity(launchIntent)) return true
    }

    val marketIntent =
      Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (safeStartActivity(marketIntent)) return true

    val webStoreIntent =
      Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
      ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return safeStartActivity(webStoreIntent)
  }

  /**
   * Launches the installed Mono AI Chat app with the user's typed or tapped prompt.
   * First attempts an explicit `ACTION_SEND` (`text/plain`) carrying `Intent.EXTRA_TEXT`
   * and prompt/query extras, then falls back to the package's main launch intent with the
   * same extras. Returns `false` if Mono AI Chat is not installed so the caller can show
   * a dark glass toast + web search fallback.
   */
  fun launchMonoAiChatWithPrompt(packageName: String, prompt: String): Boolean {
    val cleanPrompt = prompt.trim()
    val launchIntent = pm.getLaunchIntentForPackage(packageName) ?: return false

    if (cleanPrompt.isNotEmpty()) {
      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          `package` = packageName
          putExtra(Intent.EXTRA_TEXT, cleanPrompt)
          putExtra("query", cleanPrompt)
          putExtra("prompt", cleanPrompt)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (sendIntent.resolveActivity(pm) != null && safeStartActivity(sendIntent)) {
        return true
      }
    }

    launchIntent.apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      if (cleanPrompt.isNotEmpty()) {
        putExtra(Intent.EXTRA_TEXT, cleanPrompt)
        putExtra("query", cleanPrompt)
        putExtra("prompt", cleanPrompt)
      }
    }
    return safeStartActivity(launchIntent)
  }

  fun getVersionName(): String =
    runCatching {
      val pkgInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
          @Suppress("DEPRECATION")
          pm.getPackageInfo(context.packageName, 0)
        }
      pkgInfo.versionName ?: "1.0"
    }.getOrDefault("1.0")

  private fun safeStartActivity(intent: Intent): Boolean =
    try {
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    } catch (_: SecurityException) {
      false
    }

  /**
   * Normalizes every Android app icon (AdaptiveIconDrawable and legacy cutout/circle PNGs) into a
   * full-bleed square ARGB_8888 bitmap so our continuous iOS squircle mask never shows mixed
   * circles, teardrops, transparent gaps, or awkward cutouts.
   */
  private fun drawableToNormalizedBitmap(drawable: Drawable, targetSizePx: Int): ImageBitmap {
    // 1. Android 8+ Adaptive Icons: render background & foreground directly without OEM shape mask.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
      val bitmap = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      val bg = drawable.background
      val extraInset = (targetSizePx * 0.27f).toInt()
      if (bg != null) {
        bg.setBounds(-extraInset, -extraInset, targetSizePx + extraInset, targetSizePx + extraInset)
        bg.draw(canvas)
      } else {
        canvas.drawColor(Color.rgb(18, 24, 38))
      }
      drawable.foreground?.let { fg ->
        // Slight scale-up matches iOS optical glyph balance cleanly inside a 23% squircle.
        val fgInset = (targetSizePx * 0.20f).toInt()
        fg.setBounds(-fgInset, -fgInset, targetSizePx + fgInset, targetSizePx + fgInset)
        fg.draw(canvas)
      }
      if (isCornerTransparent(bitmap)) {
        val bounds = computeOpaqueBounds(bitmap)
        val plateColor = pickBalancedPlateColor(bitmap, bounds)
        val filled = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val fillCanvas = Canvas(filled)
        fillCanvas.drawColor(plateColor)
        fillCanvas.drawBitmap(bitmap, 0f, 0f, null)
        bitmap.recycle()
        return filled.asImageBitmap()
      }
      return bitmap.asImageBitmap()
    }

    // 2. Legacy/OEM drawables: render to scratch canvas, detect transparent cutout corners,
    // and expand cleanly edge-to-edge on a color-matched plate with zero white border gaps.
    val raw = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
    val rawCanvas = Canvas(raw)
    drawable.setBounds(0, 0, targetSizePx, targetSizePx)
    drawable.draw(rawCanvas)

    val cornerClear = isCornerTransparent(raw)
    if (!cornerClear) {
      return raw.asImageBitmap()
    }

    val bounds = computeOpaqueBounds(raw)
    val plateColor = pickBalancedPlateColor(raw, bounds)

    val out = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
    val outCanvas = Canvas(out)
    outCanvas.drawColor(plateColor)

    val bw = (bounds.width()).coerceAtLeast(1)
    val bh = (bounds.height()).coerceAtLeast(1)
    val maxDim = maxOf(bw, bh).toFloat()
    val desiredSize = targetSizePx * 0.96f
    val scale = desiredSize / maxDim
    val drawW = bw * scale
    val drawH = bh * scale
    val left = (targetSizePx - drawW) / 2f
    val top = (targetSizePx - drawH) / 2f
    val dst = Rect(left.toInt(), top.toInt(), (left + drawW).toInt(), (top + drawH).toInt())
    outCanvas.drawBitmap(raw, bounds, dst, null)
    raw.recycle()
    return out.asImageBitmap()
  }

  private fun isCornerTransparent(bitmap: Bitmap): Boolean {
    val w = bitmap.width
    val h = bitmap.height
    val inset = (w * 0.08f).toInt().coerceAtLeast(2)
    val samples =
      listOf(
        bitmap.getPixel(inset, inset),
        bitmap.getPixel(w - 1 - inset, inset),
        bitmap.getPixel(inset, h - 1 - inset),
        bitmap.getPixel(w - 1 - inset, h - 1 - inset),
      )
    return samples.count { Color.alpha(it) < 200 } >= 2
  }

  private fun computeOpaqueBounds(bitmap: Bitmap): Rect {
    val w = bitmap.width
    val h = bitmap.height
    var minX = w
    var minY = h
    var maxX = 0
    var maxY = 0
    val step = 2
    for (y in 0 until h step step) {
      for (x in 0 until w step step) {
        if (Color.alpha(bitmap.getPixel(x, y)) > 32) {
          if (x < minX) minX = x
          if (y < minY) minY = y
          if (x > maxX) maxX = x
          if (y > maxY) maxY = y
        }
      }
    }
    return if (minX >= maxX || minY >= maxY) {
      Rect(0, 0, w, h)
    } else {
      Rect(minX, minY, (maxX + step).coerceAtMost(w), (maxY + step).coerceAtMost(h))
    }
  }

  private fun pickBalancedPlateColor(bitmap: Bitmap, bounds: Rect): Int {
    val cx = bounds.centerX().coerceIn(0, bitmap.width - 1)
    val cy = bounds.centerY().coerceIn(0, bitmap.height - 1)
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0
    // Sample near perimeter of opaque artwork so solid circle icons seamlessly expand outward.
    val edgeStep = maxOf(4, bounds.width() / 16)
    for (x in bounds.left until bounds.right step edgeStep) {
      val topY = (bounds.top + bounds.height() / 6).coerceIn(0, bitmap.height - 1)
      val botY = (bounds.bottom - bounds.height() / 6).coerceIn(0, bitmap.height - 1)
      for (py in listOf(topY, botY)) {
        val px = bitmap.getPixel(x.coerceIn(0, bitmap.width - 1), py)
        if (Color.alpha(px) > 220) {
          rSum += Color.red(px)
          gSum += Color.green(px)
          bSum += Color.blue(px)
          count++
        }
      }
    }
    // Check average luminance at center if perimeter wasn't dense enough.
    if (count == 0) {
      val p = bitmap.getPixel(cx, cy)
      val lum = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p)
      return if (lum > 185) Color.rgb(24, 28, 36) else Color.WHITE
    }
    val avgR = (rSum / count).toInt()
    val avgG = (gSum / count).toInt()
    val avgB = (bSum / count).toInt()
    val lum = 0.299 * avgR + 0.587 * avgG + 0.114 * avgB
    return if (lum > 228) Color.WHITE else Color.rgb(avgR, avgG, avgB)
  }

  companion object {
    private const val ICON_CACHE_SIZE_PX = 224
    const val DEFAULT_ESSENTIAL_HOME_COUNT = 4

    /** Loose/test icons permanently excluded from the minimal default Home Screen layout. */
    private val EXCLUDED_DEFAULT_HOME_PACKAGES =
      setOf(
        "com.google.android.gm",
        "com.google.android.apps.maps",
        "com.google.android.youtube",
        "com.google.android.calendar",
        "com.google.android.apps.docs",
        "com.google.android.apps.drive",
        "com.google.android.apps.nbu.files",
        "com.google.android.documentsui",
        "com.android.documentsui",
        "com.google.android.apps.youtube.music",
        "com.google.android.apps.safetyhub",
      )

    private val EXCLUDED_DEFAULT_HOME_KEYWORDS =
      listOf("mtaas", "safety")

    /** Ordered 4 essential slots for the left 2×2 block on Page 1. */
    private val ESSENTIAL_LEFT_SLOTS: List<Pair<List<String>, List<String>>> =
      listOf(
        listOf(
          "com.google.android.deskclock",
          "com.android.deskclock",
          "com.sec.android.app.clockpackage",
        ) to listOf("clock", "alarm"),
        listOf(
          "com.android.settings",
          "com.samsung.android.settings",
        ) to listOf("settings"),
        listOf(
          "com.vivo.gallery",
          "com.bbk.gallery",
          "com.android.gallery3d",
          "com.sec.android.gallery3d",
          "com.oneplus.gallery",
          "com.google.android.apps.photosgo",
          "com.google.android.apps.photos",
        ) to listOf("albums", "gallery", "photos"),
        listOf(
          "com.android.vending",
        ) to listOf("play store", "playstore"),
      )

    fun isExcludedDefaultHomeApp(app: AppEntry): Boolean {
      val pkg = app.packageName.lowercase()
      val lbl = app.searchKey.ifBlank { app.label.lowercase() }
      if (pkg in EXCLUDED_DEFAULT_HOME_PACKAGES) return true
      return EXCLUDED_DEFAULT_HOME_KEYWORDS.any { kw -> pkg.contains(kw) || lbl.contains(kw) }
    }

    /**
     * Resolves ONLY the 4 essential left-side 2×2 Home Screen apps:
     * Clock, Settings, Albums (Photos/Gallery), and Play Store.
     */
    fun pickEssentialLeftHomeApps(
      allApps: List<AppEntry>,
      dockPackages: Collection<String>,
      maxCount: Int = DEFAULT_ESSENTIAL_HOME_COUNT,
    ): List<AppEntry> {
      if (allApps.isEmpty() || maxCount <= 0) return emptyList()
      val excluded = dockPackages.toHashSet()
      val installedByPackage = allApps.associateBy { it.packageName }
      val selected = LinkedHashMap<String, AppEntry>()

      for ((candidates, keywords) in ESSENTIAL_LEFT_SLOTS) {
        if (selected.size >= maxCount) break
        val matched =
          candidates
            .firstOrNull { pkg -> pkg in installedByPackage && pkg !in excluded && pkg !in selected }
            ?.let { installedByPackage[it] }
            ?: allApps.firstOrNull { app ->
              app.packageName !in excluded &&
                app.packageName !in selected &&
                !isExcludedDefaultHomeApp(app) &&
                keywords.any { kw -> app.searchKey == kw || app.searchKey.startsWith("$kw ") }
            }
        if (matched != null) {
          selected[matched.packageName] = matched
        }
      }
      return selected.values.take(maxCount)
    }
  }
}
