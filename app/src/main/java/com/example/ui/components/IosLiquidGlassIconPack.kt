package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Built-in Full-Color 3D iOS Liquid Glass Squircle core system icons. */
enum class IosSystemIconKind {
  PHONE,
  MESSAGES,
  CAMERA,
  PHOTOS,
  CALENDAR,
  CLOCK,
  WEATHER,
  SETTINGS,
  FILES,
  MUSIC,
  MAPS,
  CONTACTS,
  CALCULATOR,
  MAIL,
  NOTES,
  BROWSER,
}

/**
 * Maps installed core Android system applications to built-in 3D iOS Liquid Glass icons while
 * leaving third-party apps (WhatsApp, Instagram, YouTube, Telegram, Threads, Spotify, etc.) intact
 * so they receive our universal squircle Liquid Glass wrapper.
 */
object IosSystemIconMapper {

  private val THIRD_PARTY_PROTECTED_TOKENS =
    listOf(
      "whatsapp",
      "instagram",
      "youtube",
      "telegram",
      "threads",
      "tiktok",
      "snapchat",
      "facebook",
      "messenger",
      "discord",
      "signal",
      "viber",
      "skype",
      "spotify",
      "netflix",
      "primevideo",
      "hotstar",
      "disney",
      "twitter",
      "linkedin",
      "reddit",
      "pinterest",
      "slack",
      "teams",
      "zoom",
      "meet",
      "waze",
      "soundcloud",
      "shazam",
      "twitch",
      "canva",
      "lightroom",
      "snapseed",
      "picsart",
      "capcut",
      "notion",
      "evernote",
      "dropbox",
      "onedrive",
      "truecaller",
    )

  private val PHONE_PACKAGES =
    setOf(
      "com.google.android.dialer",
      "com.android.dialer",
      "com.android.phone",
      "com.android.incallui",
      "com.samsung.android.dialer",
      "com.oneplus.dialer",
      "com.coloros.dialer",
      "com.oplus.dialer",
      "com.miui.phone",
      "com.vivo.dialer",
      "com.oppo.dialer",
      "com.huawei.dialer",
      "com.motorola.dialer",
      "com.nothing.dialer",
    )

  private val MESSAGES_PACKAGES =
    setOf(
      "com.google.android.apps.messaging",
      "com.android.mms",
      "com.android.messaging",
      "com.samsung.android.messaging",
      "com.oneplus.mms",
      "com.coloros.mms",
      "com.oplus.mms",
      "com.miui.mms",
      "com.vivo.message",
      "com.motorola.messaging",
      "com.huawei.message",
    )

  private val CAMERA_PACKAGES =
    setOf(
      "com.android.camera",
      "com.android.camera2",
      "com.google.android.GoogleCamera",
      "com.sec.android.app.camera",
      "com.oneplus.camera",
      "com.oplus.camera",
      "com.coloros.camera",
      "com.miui.camera",
      "com.motorola.camera",
      "com.motorola.camera2",
      "com.motorola.camera3",
      "com.vivo.camera",
      "com.oppo.camera",
      "com.huawei.camera",
      "com.sonyericsson.android.camera",
      "com.asus.camera",
      "com.nothing.camera",
    )

  private val PHOTOS_PACKAGES =
    setOf(
      "com.google.android.apps.photos",
      "com.android.gallery3d",
      "com.sec.android.gallery3d",
      "com.oneplus.gallery",
      "com.coloros.gallery3d",
      "com.oplus.gallery3d",
      "com.miui.gallery",
      "com.vivo.gallery",
      "com.motorola.MotGallery2",
      "com.huawei.photos",
      "com.apple.photos",
    )

  private val CALENDAR_PACKAGES =
    setOf(
      "com.google.android.calendar",
      "com.android.calendar",
      "com.samsung.android.calendar",
      "com.oneplus.calendar",
      "com.coloros.calendar",
      "com.oplus.calendar",
      "com.miui.calendar",
      "com.vivo.calendar",
      "com.huawei.calendar",
      "com.motorola.calendar",
    )

  private val CLOCK_PACKAGES =
    setOf(
      "com.google.android.deskclock",
      "com.android.deskclock",
      "com.android.clock",
      "com.sec.android.app.clockpackage",
      "com.oneplus.deskclock",
      "com.coloros.alarmclock",
      "com.oplus.alarmclock",
      "com.miui.deskclock",
      "com.vivo.alarmclock",
      "com.huawei.deskclock",
      "com.motorola.timeweatherwidget",
    )

  private val WEATHER_PACKAGES =
    setOf(
      "com.google.android.apps.weather",
      "com.sec.android.daemonapp",
      "com.oneplus.weather",
      "com.coloros.weather",
      "com.coloros.weather2",
      "com.oplus.weather",
      "com.miui.weather2",
      "com.vivo.weather",
      "com.huawei.android.totemweather",
      "com.motorola.weather",
      "com.accuweather.android",
      "com.weather.Weather",
    )

  private val SETTINGS_PACKAGES =
    setOf(
      "com.android.settings",
      "com.samsung.android.settings",
      "com.miui.settings",
      "com.coloros.settings",
      "com.oplus.settings",
      "com.huawei.settings",
    )

  private val FILES_PACKAGES =
    setOf(
      "com.google.android.apps.nbu.files",
      "com.android.documentsui",
      "com.google.android.documentsui",
      "com.sec.android.app.myfiles",
      "com.coloros.filemanager",
      "com.oplus.filemanager",
      "com.miui.filemanager",
      "com.oneplus.filemanager",
      "com.vivo.filemanager",
      "com.huawei.filemanager",
      "com.android.filemanager",
      "com.android.fileexplorer",
      "com.mi.android.globalFileexplorer",
      "com.asus.filemanager",
    )

  private val MUSIC_PACKAGES =
    setOf(
      "com.google.android.music",
      "com.android.music",
      "com.sec.android.app.music",
      "com.oneplus.music",
      "com.coloros.music",
      "com.oplus.music",
      "com.miui.player",
      "com.vivo.music",
      "com.huawei.music",
      "com.apple.android.music",
    )

  private val MAPS_PACKAGES =
    setOf(
      "com.google.android.apps.maps",
      "com.android.maps",
      "com.autonavi.minimap",
      "com.here.app.maps",
    )

  private val CONTACTS_PACKAGES =
    setOf(
      "com.google.android.contacts",
      "com.android.contacts",
      "com.samsung.android.app.contacts",
      "com.oneplus.contacts",
      "com.coloros.contacts",
      "com.oplus.contacts",
      "com.miui.contacts",
      "com.vivo.contacts",
      "com.huawei.contacts",
    )

  private val CALCULATOR_PACKAGES =
    setOf(
      "com.google.android.calculator",
      "com.android.calculator",
      "com.android.calculator2",
      "com.sec.android.app.popupcalculator",
      "com.oneplus.calculator",
      "com.coloros.calculator",
      "com.oplus.calculator",
      "com.miui.calculator",
      "com.vivo.calculator",
      "com.huawei.calculator",
    )

  private val MAIL_PACKAGES =
    setOf(
      "com.google.android.gm",
      "com.android.email",
      "com.samsung.android.email.provider",
      "com.oneplus.email",
      "com.coloros.email",
      "com.oplus.email",
      "com.miui.email",
      "com.huawei.email",
      "com.yahoo.mobile.client.android.mail",
    )

  private val NOTES_PACKAGES =
    setOf(
      "com.google.android.keep",
      "com.samsung.android.app.notes",
      "com.oneplus.note",
      "com.coloros.note",
      "com.oplus.note",
      "com.miui.notes",
      "com.vivo.notes",
      "com.huawei.notepad",
      "com.android.notes",
      "com.android.notepad",
      "com.motorola.notes",
    )

  private val BROWSER_PACKAGES =
    setOf(
      "com.android.chrome",
      "com.google.android.apps.chrome",
      "com.android.browser",
      "com.android.chromium",
      "org.chromium.chrome",
      "com.sec.android.app.sbrowser",
      "com.heytap.browser",
      "com.coloros.browser",
      "com.oplus.browser",
      "com.mi.globalbrowser",
      "com.vivo.browser",
      "com.huawei.browser",
      "com.opera.browser",
      "com.brave.browser",
      "org.mozilla.firefox",
      "com.microsoft.emmx",
    )

  fun resolve(packageName: String, label: String): IosSystemIconKind? {
    if (packageName.isEmpty() && label.isEmpty()) return null
    val pkg = packageName.trim()
    val pkgLower = pkg.lowercase(Locale.ENGLISH)
    val lbl = label.trim().lowercase(Locale.ENGLISH)

    // 1. Exact known system package match always wins first.
    when {
      pkg in PHONE_PACKAGES -> return IosSystemIconKind.PHONE
      pkg in MESSAGES_PACKAGES -> return IosSystemIconKind.MESSAGES
      pkg in CAMERA_PACKAGES -> return IosSystemIconKind.CAMERA
      pkg in PHOTOS_PACKAGES -> return IosSystemIconKind.PHOTOS
      pkg in CALENDAR_PACKAGES -> return IosSystemIconKind.CALENDAR
      pkg in CLOCK_PACKAGES -> return IosSystemIconKind.CLOCK
      pkg in WEATHER_PACKAGES -> return IosSystemIconKind.WEATHER
      pkg in SETTINGS_PACKAGES -> return IosSystemIconKind.SETTINGS
      pkg in FILES_PACKAGES -> return IosSystemIconKind.FILES
      pkg in MUSIC_PACKAGES -> return IosSystemIconKind.MUSIC
      pkg in MAPS_PACKAGES -> return IosSystemIconKind.MAPS
      pkg in CONTACTS_PACKAGES -> return IosSystemIconKind.CONTACTS
      pkg in CALCULATOR_PACKAGES -> return IosSystemIconKind.CALCULATOR
      pkg in MAIL_PACKAGES -> return IosSystemIconKind.MAIL
      pkg in NOTES_PACKAGES -> return IosSystemIconKind.NOTES
      pkg in BROWSER_PACKAGES -> return IosSystemIconKind.BROWSER
    }

    // 2. Protect popular third-party apps from accidental label/substring collisions.
    if (THIRD_PARTY_PROTECTED_TOKENS.any { pkgLower.contains(it) || lbl.contains(it) }) {
      return null
    }

    // 3. Clean exact-label fallback for OEM-branded system apps.
    return when (lbl) {
      "phone", "dialer", "calls", "telephone" -> IosSystemIconKind.PHONE
      "messages", "messaging", "sms", "text messages" -> IosSystemIconKind.MESSAGES
      "camera" -> IosSystemIconKind.CAMERA
      "photos", "gallery", "album", "albums" -> IosSystemIconKind.PHOTOS
      "calendar" -> IosSystemIconKind.CALENDAR
      "clock", "alarm", "alarms", "timer" -> IosSystemIconKind.CLOCK
      "weather" -> IosSystemIconKind.WEATHER
      "settings", "system settings" -> IosSystemIconKind.SETTINGS
      "files", "my files", "file manager", "files by google", "file explorer" -> IosSystemIconKind.FILES
      "music", "music player", "apple music", "mi music", "samsung music" -> IosSystemIconKind.MUSIC
      "maps", "google maps", "apple maps" -> IosSystemIconKind.MAPS
      "contacts", "address book" -> IosSystemIconKind.CONTACTS
      "calculator", "calc" -> IosSystemIconKind.CALCULATOR
      "mail", "gmail", "email", "inbox" -> IosSystemIconKind.MAIL
      "notes", "note", "keep", "keep notes", "notepad", "memos", "memo" -> IosSystemIconKind.NOTES
      "browser", "chrome", "internet", "safari", "web browser", "samsung internet", "mi browser" ->
        IosSystemIconKind.BROWSER
      else -> {
        // Also recognize OEM dialer/camera/settings/filemanager package suffixes cleanly.
        when {
          pkgLower.endsWith(".dialer") -> IosSystemIconKind.PHONE
          pkgLower.endsWith(".mms") || pkgLower.endsWith(".messaging") -> IosSystemIconKind.MESSAGES
          pkgLower.endsWith(".camera") || pkgLower.endsWith(".camera2") -> IosSystemIconKind.CAMERA
          pkgLower.endsWith(".gallery") || pkgLower.endsWith(".gallery3d") -> IosSystemIconKind.PHOTOS
          pkgLower.endsWith(".calendar") -> IosSystemIconKind.CALENDAR
          pkgLower.endsWith(".deskclock") || pkgLower.endsWith(".alarmclock") -> IosSystemIconKind.CLOCK
          pkgLower.endsWith(".weather") || pkgLower.endsWith(".weather2") -> IosSystemIconKind.WEATHER
          pkgLower.endsWith(".settings") -> IosSystemIconKind.SETTINGS
          pkgLower.endsWith(".filemanager") || pkgLower.endsWith(".fileexplorer") || pkgLower.endsWith(".documentsui") ->
            IosSystemIconKind.FILES
          pkgLower.endsWith(".contacts") -> IosSystemIconKind.CONTACTS
          pkgLower.endsWith(".calculator") || pkgLower.endsWith(".calculator2") -> IosSystemIconKind.CALCULATOR
          pkgLower.endsWith(".email") -> IosSystemIconKind.MAIL
          pkgLower.endsWith(".notes") || pkgLower.endsWith(".notepad") -> IosSystemIconKind.NOTES
          pkgLower.endsWith(".browser") -> IosSystemIconKind.BROWSER
          else -> null
        }
      }
    }
  }
}

/** Dispatches to the full-color 3D iOS Liquid Glass vector/canvas icon artwork. */
@Composable
fun IosSystemIconArtwork(
  kind: IosSystemIconKind,
  modifier: Modifier = Modifier,
) {
  when (kind) {
    IosSystemIconKind.PHONE -> PhoneIosIcon(modifier)
    IosSystemIconKind.MESSAGES -> MessagesIosIcon(modifier)
    IosSystemIconKind.CAMERA -> CameraIosIcon(modifier)
    IosSystemIconKind.PHOTOS -> PhotosIosIcon(modifier)
    IosSystemIconKind.CALENDAR -> CalendarIosIcon(modifier)
    IosSystemIconKind.CLOCK -> ClockIosIcon(modifier)
    IosSystemIconKind.WEATHER -> WeatherIosIcon(modifier)
    IosSystemIconKind.SETTINGS -> SettingsIosIcon(modifier)
    IosSystemIconKind.FILES -> FilesIosIcon(modifier)
    IosSystemIconKind.MUSIC -> MusicIosIcon(modifier)
    IosSystemIconKind.MAPS -> MapsIosIcon(modifier)
    IosSystemIconKind.CONTACTS -> ContactsIosIcon(modifier)
    IosSystemIconKind.CALCULATOR -> CalculatorIosIcon(modifier)
    IosSystemIconKind.MAIL -> MailIosIcon(modifier)
    IosSystemIconKind.NOTES -> NotesIosIcon(modifier)
    IosSystemIconKind.BROWSER -> BrowserIosIcon(modifier)
  }
}

// 1. Phone — vibrant green gradient squircle with crisp white tilted handset.
@Composable
private fun PhoneIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF6CF381),
          0.52f to Color(0xFF2ED14B),
          1.0f to Color(0xFF0FB62E),
        ),
    )
    // Soft ambient radial glow behind handset.
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.36f),
          radius = w * 0.56f,
        ),
      radius = w * 0.56f,
      center = Offset(w * 0.5f, h * 0.36f),
    )

    val handset = buildHandsetPath(w, h)
    // Subtle 3D drop shadow.
    withTransform({ translate(left = 0f, top = h * 0.025f) }) {
      drawPath(handset, color = Color(0xFF065F17).copy(alpha = 0.26f))
    }
    drawPath(
      handset,
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFEFFFF2))),
    )
  }
}

private fun buildHandsetPath(w: Float, h: Float): Path =
  Path().apply {
    // Classic iOS rounded receiver handset spanning ~22%..78%.
    moveTo(w * 0.31f, h * 0.23f)
    cubicTo(w * 0.35f, h * 0.20f, w * 0.39f, h * 0.22f, w * 0.42f, h * 0.26f)
    lineTo(w * 0.46f, h * 0.34f)
    cubicTo(w * 0.475f, h * 0.37f, w * 0.465f, h * 0.40f, w * 0.44f, h * 0.42f)
    lineTo(w * 0.405f, h * 0.45f)
    // Smooth inner curve sweeping toward lower-right mouthpiece.
    cubicTo(w * 0.435f, h * 0.52f, w * 0.49f, h * 0.575f, w * 0.56f, h * 0.605f)
    lineTo(w * 0.59f, h * 0.57f)
    cubicTo(w * 0.61f, h * 0.545f, w * 0.64f, h * 0.535f, w * 0.67f, h * 0.55f)
    lineTo(w * 0.75f, h * 0.59f)
    cubicTo(w * 0.79f, h * 0.615f, w * 0.805f, h * 0.66f, w * 0.775f, h * 0.70f)
    lineTo(w * 0.73f, h * 0.75f)
    cubicTo(w * 0.68f, h * 0.795f, w * 0.59f, h * 0.795f, w * 0.49f, h * 0.73f)
    cubicTo(w * 0.36f, h * 0.645f, w * 0.265f, h * 0.53f, w * 0.225f, h * 0.405f)
    cubicTo(w * 0.205f, h * 0.335f, w * 0.22f, h * 0.29f, w * 0.26f, h * 0.26f)
    close()
  }

// 2. Messages — bright green gradient squircle with crisp white speech bubble.
@Composable
private fun MessagesIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF72F585),
          0.52f to Color(0xFF28CE45),
          1.0f to Color(0xFF0AB32B),
        ),
    )

    val bubble =
      Path().apply {
        addOval(
          androidx.compose.ui.geometry.Rect(
            left = w * 0.16f,
            top = h * 0.21f,
            right = w * 0.84f,
            bottom = h * 0.74f,
          ),
        )
      }
    val tail =
      Path().apply {
        moveTo(w * 0.30f, h * 0.65f)
        cubicTo(w * 0.28f, h * 0.73f, w * 0.24f, h * 0.79f, w * 0.19f, h * 0.81f)
        cubicTo(w * 0.29f, h * 0.80f, w * 0.38f, h * 0.75f, w * 0.42f, h * 0.69f)
        close()
      }

    // Soft depth shadow beneath bubble.
    withTransform({ translate(left = 0f, top = h * 0.025f) }) {
      drawPath(bubble, color = Color(0xFF045D16).copy(alpha = 0.22f))
      drawPath(tail, color = Color(0xFF045D16).copy(alpha = 0.22f))
    }
    val whiteBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFECFFF0)))
    drawPath(tail, brush = whiteBrush)
    drawPath(bubble, brush = whiteBrush)
  }
}

// 3. Camera — metallic brushed-silver/dark-grey lens body with realistic 3D glass aperture.
@Composable
private fun CameraIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f

    // Brushed metallic dark-grey housing.
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF5A606A),
          0.45f to Color(0xFF393E46),
          1.0f to Color(0xFF21252B),
        ),
    )

    // Subtle upper metallic camera plate accent.
    drawRoundRect(
      brush =
        Brush.verticalGradient(
          listOf(Color(0xFFDDE3EC).copy(alpha = 0.22f), Color.Transparent),
        ),
      topLeft = Offset(w * 0.08f, h * 0.08f),
      size = Size(w * 0.84f, h * 0.30f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
    )

    // Camera body contour.
    val bodyPath =
      Path().apply {
        addRoundRect(
          androidx.compose.ui.geometry.RoundRect(
            left = w * 0.14f,
            top = h * 0.28f,
            right = w * 0.86f,
            bottom = h * 0.77f,
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
          ),
        )
        // Top viewfinder prism hump.
        addRoundRect(
          androidx.compose.ui.geometry.RoundRect(
            left = w * 0.34f,
            top = h * 0.20f,
            right = w * 0.66f,
            bottom = h * 0.34f,
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
          ),
        )
      }
    drawPath(
      bodyPath,
      brush =
        Brush.verticalGradient(
          listOf(Color(0xFF3A3F47), Color(0xFF23272E), Color(0xFF15181D)),
        ),
    )
    drawPath(
      bodyPath,
      color = Color.White.copy(alpha = 0.20f),
      style = Stroke(width = w * 0.015f),
    )

    // Small warm flash LED dot top-right.
    drawCircle(
      color = Color(0xFFFFD60A),
      radius = w * 0.036f,
      center = Offset(w * 0.745f, h * 0.37f),
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.80f),
      radius = w * 0.016f,
      center = Offset(w * 0.737f, h * 0.362f),
    )

    // Outer chrome lens barrel ring.
    drawCircle(
      brush =
        Brush.linearGradient(
          listOf(Color(0xFF9EA6B2), Color(0xFF2A2F38), Color(0xFFCFD6E0), Color(0xFF1B1E24)),
          start = Offset(cx - w * 0.25f, cy - w * 0.25f),
          end = Offset(cx + w * 0.25f, cy + w * 0.25f),
        ),
      radius = w * 0.245f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = Color(0xFF0A0D12),
      radius = w * 0.205f,
      center = Offset(cx, cy),
    )

    // Multi-layered 3D optical glass aperture reflections.
    drawCircle(
      brush =
        Brush.radialGradient(
          0.0f to Color(0xFF060812),
          0.42f to Color(0xFF162458),
          0.70f to Color(0xFF2563EB),
          0.86f to Color(0xFF06B6D4),
          1.0f to Color(0xFF0F172A),
          center = Offset(cx - w * 0.03f, cy - w * 0.03f),
          radius = w * 0.19f,
        ),
      radius = w * 0.175f,
      center = Offset(cx, cy),
    )
    // Inner green/violet optical coating glints.
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color(0xFF34D399).copy(alpha = 0.55f), Color.Transparent),
          center = Offset(cx + w * 0.055f, cy + w * 0.06f),
          radius = w * 0.085f,
        ),
      radius = w * 0.085f,
      center = Offset(cx + w * 0.055f, cy + w * 0.06f),
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color(0xFFA78BFA).copy(alpha = 0.50f), Color.Transparent),
          center = Offset(cx - w * 0.065f, cy - w * 0.055f),
          radius = w * 0.07f,
        ),
      radius = w * 0.07f,
      center = Offset(cx - w * 0.065f, cy - w * 0.055f),
    )
    // Dark inner pupil core.
    drawCircle(
      color = Color(0xFF04060D),
      radius = w * 0.072f,
      center = Offset(cx, cy),
    )
    // Specular glass crescent sparkles.
    drawCircle(
      color = Color.White.copy(alpha = 0.88f),
      radius = w * 0.028f,
      center = Offset(cx - w * 0.062f, cy - w * 0.062f),
    )
    drawCircle(
      color = Color(0xFF93C5FD).copy(alpha = 0.72f),
      radius = w * 0.015f,
      center = Offset(cx + w * 0.048f, cy + w * 0.052f),
    )
  }
}

// 4. Photos — pure white squircle with colorful 8-petal translucent flower pinwheel.
@Composable
private fun PhotosIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F6FB))),
    )
    val cx = w * 0.5f
    val cy = h * 0.5f
    val petalColors =
      listOf(
        Color(0xFFFF9F0A), // 0° top orange
        Color(0xFFFFCC00), // 45° yellow
        Color(0xFF7DD83A), // 90° lime green
        Color(0xFF30B0C7), // 135° teal
        Color(0xFF007AFF), // 180° royal blue
        Color(0xFF5856D6), // 225° indigo-violet
        Color(0xFFAF52DE), // 270° purple-magenta
        Color(0xFFFF375F), // 315° rose-red
      )
    val petalW = w * 0.21f
    val petalH = h * 0.34f
    val offsetY = h * 0.225f
    val corner = CornerRadius(petalW / 2f, petalW / 2f)

    petalColors.forEachIndexed { index, color ->
      rotate(degrees = index * 45f, pivot = Offset(cx, cy)) {
        drawRoundRect(
          color = color.copy(alpha = 0.80f),
          topLeft = Offset(cx - petalW / 2f, cy - offsetY - petalH / 2f),
          size = Size(petalW, petalH),
          cornerRadius = corner,
          blendMode = BlendMode.Multiply,
        )
      }
    }
    // Clean luminous pinhole center.
    drawCircle(
      color = Color.White.copy(alpha = 0.82f),
      radius = w * 0.045f,
      center = Offset(cx, cy),
    )
  }
}

// 5. Calendar — white squircle with red top header & live day/date number.
@Composable
private fun CalendarIosIcon(modifier: Modifier = Modifier) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(60_000L)
    }
  }
  val (weekdayText, dayText) =
    remember(nowMillis) {
      val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
      val dow = SimpleDateFormat("EEE", Locale.ENGLISH).format(cal.time).uppercase(Locale.ENGLISH)
      val day = cal.get(Calendar.DAY_OF_MONTH).toString()
      dow to day
    }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF2F4F8)))),
  ) {
    val iconSize = maxWidth
    val isCompact = iconSize < 34.dp
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
      // Vivid crimson header band.
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(iconSize * 0.28f)
            .background(
              Brush.verticalGradient(listOf(Color(0xFFFF4B40), Color(0xFFE5241D))),
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (!isCompact) {
          Text(
            text = weekdayText,
            color = Color.White,
            fontSize = (iconSize.value * 0.16f).coerceIn(7f, 13f).sp,
            lineHeight = (iconSize.value * 0.18f).coerceIn(8f, 14f).sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
          )
        }
      }
      // Large live date number centered on crisp white lower sheet.
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = dayText,
          color = Color(0xFF1C1C1E),
          fontSize = (iconSize.value * (if (isCompact) 0.46f else 0.50f)).coerceIn(9f, 36f).sp,
          lineHeight = (iconSize.value * (if (isCompact) 0.48f else 0.52f)).coerceIn(10f, 38f).sp,
          fontWeight = FontWeight.Light,
          maxLines = 1,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

// 6. Clock — crisp white analog dial with live moving hands inside a dark squircle frame.
@Composable
private fun ClockIosIcon(modifier: Modifier = Modifier) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }
  val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
  val sec = cal.get(Calendar.SECOND)
  val min = cal.get(Calendar.MINUTE)
  val hr = cal.get(Calendar.HOUR)

  val numberPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(20, 22, 26)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val showNumerals = maxWidth >= 34.dp
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val cx = w / 2f
      val cy = h / 2f
      val center = Offset(cx, cy)

      // Dark obsidian outer squircle housing.
      drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF23262E), Color(0xFF0A0B0E))),
      )

      // Pure white analog dial face.
      val dialR = w * 0.42f
      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(Color.White, Color(0xFFF3F5F9)),
            center = Offset(cx, cy - dialR * 0.15f),
            radius = dialR * 1.15f,
          ),
        radius = dialR,
        center = center,
      )

      // Hour ticks (and crisp minute ticks when large enough).
      val tickStep = if (showNumerals) 1 else 5
      for (i in 0 until 60 step tickStep) {
        val angle = (i * 6.0 - 90.0) * (PI / 180.0)
        val isHour = i % 5 == 0
        val inner = dialR * (if (isHour) 0.80f else 0.86f)
        val outer = dialR * 0.94f
        drawLine(
          color = if (isHour) Color(0xFF1F242C) else Color(0xFFB0B7C3),
          start = Offset(cx + (cos(angle) * inner).toFloat(), cy + (sin(angle) * inner).toFloat()),
          end = Offset(cx + (cos(angle) * outer).toFloat(), cy + (sin(angle) * outer).toFloat()),
          strokeWidth = (if (isHour) w * 0.024f else w * 0.011f),
          cap = StrokeCap.Round,
        )
      }

      if (showNumerals) {
        numberPaint.textSize = dialR * 0.28f
        val fm = numberPaint.fontMetrics
        val yAdjust = -(fm.ascent + fm.descent) / 2f
        val numR = dialR * 0.63f
        val native = drawContext.canvas.nativeCanvas
        for (n in 1..12 step 3) {
          val angle = (n * 30.0 - 90.0) * (PI / 180.0)
          native.drawText(
            n.toString(),
            cx + (cos(angle) * numR).toFloat(),
            cy + (sin(angle) * numR).toFloat() + yAdjust,
            numberPaint,
          )
        }
      }

      // Hour hand.
      val hrAngle = (((hr + min / 60f) * 30.0) - 90.0) * (PI / 180.0)
      drawLine(
        color = Color(0xFF111317),
        start = center,
        end = Offset(cx + (cos(hrAngle) * dialR * 0.44f).toFloat(), cy + (sin(hrAngle) * dialR * 0.44f).toFloat()),
        strokeWidth = w * 0.044f,
        cap = StrokeCap.Round,
      )

      // Minute hand.
      val minAngle = (((min + sec / 60f) * 6.0) - 90.0) * (PI / 180.0)
      drawLine(
        color = Color(0xFF111317),
        start = center,
        end = Offset(cx + (cos(minAngle) * dialR * 0.68f).toFloat(), cy + (sin(minAngle) * dialR * 0.68f).toFloat()),
        strokeWidth = w * 0.032f,
        cap = StrokeCap.Round,
      )

      // Vivid amber-orange second hand.
      val secAngle = ((sec * 6.0) - 90.0) * (PI / 180.0)
      drawLine(
        color = Color(0xFFFF9500),
        start = Offset(cx - (cos(secAngle) * dialR * 0.16f).toFloat(), cy - (sin(secAngle) * dialR * 0.16f).toFloat()),
        end = Offset(cx + (cos(secAngle) * dialR * 0.80f).toFloat(), cy + (sin(secAngle) * dialR * 0.80f).toFloat()),
        strokeWidth = w * 0.017f,
        cap = StrokeCap.Round,
      )

      drawCircle(color = Color(0xFF111317), radius = w * 0.042f, center = center)
      drawCircle(color = Color(0xFFFF9500), radius = w * 0.022f, center = center)
    }
  }
}

// 7. Weather — sky-blue gradient with glowing 3D sun behind a soft white multi-puff cloud.
@Composable
private fun WeatherIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF56C1FF),
          0.52f to Color(0xFF1E90FA),
          1.0f to Color(0xFF0B6DE2),
        ),
    )

    // Warm sun glow halo.
    val sunCenter = Offset(w * 0.60f, h * 0.37f)
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color(0xFFFFE66D).copy(alpha = 0.50f), Color.Transparent),
          center = sunCenter,
          radius = w * 0.36f,
        ),
      radius = w * 0.36f,
      center = sunCenter,
    )
    // 3D golden sun sphere.
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color(0xFFFFEE75), Color(0xFFFFBE0B), Color(0xFFF5820D)),
          center = Offset(sunCenter.x - w * 0.04f, sunCenter.y - w * 0.05f),
          radius = w * 0.24f,
        ),
      radius = w * 0.185f,
      center = sunCenter,
    )

    // Soft underside shadow beneath cloud.
    drawCloud(
      w = w,
      h = h,
      yOffset = h * 0.028f,
      brush = Brush.verticalGradient(listOf(Color(0xFF074999).copy(alpha = 0.25f), Color.Transparent)),
    )
    // 3D soft white cloud with sky-tinted underside.
    drawCloud(
      w = w,
      h = h,
      yOffset = 0f,
      brush =
        Brush.verticalGradient(
          0.0f to Color.White,
          0.68f to Color(0xFFF4F8FF),
          1.0f to Color(0xFFD5E6FA),
        ),
    )
  }
}

private fun DrawScope.drawCloud(w: Float, h: Float, yOffset: Float, brush: Brush) {
  val baseY = h * 0.61f + yOffset
  drawRoundRect(
    brush = brush,
    topLeft = Offset(w * 0.17f, baseY - h * 0.08f),
    size = Size(w * 0.58f, h * 0.22f),
    cornerRadius = CornerRadius(h * 0.11f, h * 0.11f),
  )
  drawCircle(brush = brush, radius = w * 0.155f, center = Offset(w * 0.31f, baseY - h * 0.02f))
  drawCircle(brush = brush, radius = w * 0.195f, center = Offset(w * 0.48f, baseY - h * 0.10f))
  drawCircle(brush = brush, radius = w * 0.135f, center = Offset(w * 0.64f, baseY - h * 0.01f))
}

// 8. Settings — metallic brushed-silver precision machined gears.
@Composable
private fun SettingsIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val center = Offset(cx, cy)

    // Brushed metallic aluminum base.
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFFE7ECF2),
          0.50f to Color(0xFFBDC4CE),
          1.0f to Color(0xFF8C939E),
        ),
    )

    // Dark recessed circular housing behind gear.
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFF2B2E34), Color(0xFF14161A))),
      radius = w * 0.43f,
      center = center,
    )

    // Precision outer gear teeth (24 teeth).
    val outerGear = buildGearPath(cx, cy, w * 0.365f, w * 0.415f, teeth = 24)
    drawPath(
      outerGear,
      brush =
        Brush.linearGradient(
          listOf(Color(0xFFF3F6FA), Color(0xFF9EA6B2), Color(0xFFE2E6ED), Color(0xFF6E7580)),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        ),
    )

    // Recessed inner dark channel.
    drawCircle(color = Color(0xFF1E2025), radius = w * 0.315f, center = center)

    // Inner metallic ring with 3 crisp spokes.
    val ringColor =
      Brush.verticalGradient(listOf(Color(0xFFF5F7FA), Color(0xFFAEB5C0), Color(0xFF7B828D)))
    drawCircle(
      brush = ringColor,
      radius = w * 0.255f,
      center = center,
      style = Stroke(width = w * 0.055f),
    )
    for (i in 0 until 3) {
      val rad = (i * 120.0 - 90.0) * (PI / 180.0)
      drawLine(
        brush = ringColor,
        start = Offset(cx + (cos(rad) * w * 0.07f).toFloat(), cy + (sin(rad) * w * 0.07f).toFloat()),
        end = Offset(cx + (cos(rad) * w * 0.26f).toFloat(), cy + (sin(rad) * w * 0.26f).toFloat()),
        strokeWidth = w * 0.068f,
        cap = StrokeCap.Butt,
      )
    }

    // Inner micro-gear rim around axle.
    drawCircle(
      brush = ringColor,
      radius = w * 0.105f,
      center = center,
    )
    drawCircle(
      color = Color(0xFF1D1F24),
      radius = w * 0.052f,
      center = center,
    )
    drawCircle(
      color = Color(0xFF9BA3AF),
      radius = w * 0.025f,
      center = center,
    )
  }
}

private fun buildGearPath(
  cx: Float,
  cy: Float,
  innerR: Float,
  outerR: Float,
  teeth: Int,
): Path =
  Path().apply {
    val step = (2.0 * PI) / teeth
    for (i in 0 until teeth) {
      val a0 = i * step
      val a1 = a0 + step * 0.22
      val a2 = a0 + step * 0.34
      val a3 = a0 + step * 0.66
      val a4 = a0 + step * 0.78
      val x0 = cx + (cos(a0) * innerR).toFloat()
      val y0 = cy + (sin(a0) * innerR).toFloat()
      if (i == 0) moveTo(x0, y0) else lineTo(x0, y0)
      lineTo(cx + (cos(a1) * innerR).toFloat(), cy + (sin(a1) * innerR).toFloat())
      lineTo(cx + (cos(a2) * outerR).toFloat(), cy + (sin(a2) * outerR).toFloat())
      lineTo(cx + (cos(a3) * outerR).toFloat(), cy + (sin(a3) * outerR).toFloat())
      lineTo(cx + (cos(a4) * innerR).toFloat(), cy + (sin(a4) * innerR).toFloat())
    }
    close()
  }
