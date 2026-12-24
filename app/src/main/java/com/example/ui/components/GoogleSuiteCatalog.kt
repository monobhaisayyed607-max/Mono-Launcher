package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.ui.theme.MonoGlass

const val DEFAULT_GOOGLE_FOLDER_ID = "folder_google"
const val DEFAULT_GOOGLE_FOLDER_TITLE = "Google"

@Immutable
data class GoogleSuiteAppSpec(
  val primaryPackage: String,
  val altPackages: List<String> = emptyList(),
  val label: String,
  val keywords: List<String>,
  val topColor: Color,
  val bottomColor: Color,
  val glyphTint: Color,
  val icon: ImageVector,
  val isGoogleG: Boolean = false,
) {
  val allPackages: List<String>
    get() = listOf(primaryPackage) + altPackages
}

@Immutable
sealed interface GoogleFolderSlot {
  data class Installed(val app: AppEntry) : GoogleFolderSlot
  data class Fallback(val spec: GoogleSuiteAppSpec) : GoogleFolderSlot
}

/** Ordered catalog of the 9 flagship Google apps rendered inside the default 3×3 Liquid Glass folder. */
val GoogleSuiteCatalog: List<GoogleSuiteAppSpec> =
  listOf(
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.googlequicksearchbox",
      label = "Google",
      keywords = listOf("google", "search"),
      topColor = Color(0xFFFFFFFF),
      bottomColor = Color(0xFFE7EFFA),
      glyphTint = Color(0xFF4285F4),
      icon = Icons.Rounded.Search,
      isGoogleG = true,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.gm",
      label = "Gmail",
      keywords = listOf("gmail"),
      topColor = Color(0xFFEA4335),
      bottomColor = Color(0xFFC5221F),
      glyphTint = Color.White,
      icon = Icons.Rounded.Mail,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.apps.maps",
      label = "Maps",
      keywords = listOf("maps"),
      topColor = Color(0xFF34A853),
      bottomColor = Color(0xFF1E8E3E),
      glyphTint = Color.White,
      icon = Icons.Rounded.LocationOn,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.youtube",
      label = "YouTube",
      keywords = listOf("youtube"),
      topColor = Color(0xFFFF1E1E),
      bottomColor = Color(0xFFCC0000),
      glyphTint = Color.White,
      icon = Icons.Rounded.PlayArrow,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.apps.tachyon",
      altPackages = listOf("com.google.android.apps.meetings"),
      label = "Meet",
      keywords = listOf("meet", "duo"),
      topColor = Color(0xFF00AC47),
      bottomColor = Color(0xFF00897B),
      glyphTint = Color.White,
      icon = Icons.Rounded.Videocam,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.apps.photos",
      label = "Photos",
      keywords = listOf("photos"),
      topColor = Color(0xFFFBBC04),
      bottomColor = Color(0xFFEA4335),
      glyphTint = Color.White,
      icon = Icons.Rounded.PhotoLibrary,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.calendar",
      label = "Calendar",
      keywords = listOf("calendar"),
      topColor = Color(0xFF4285F4),
      bottomColor = Color(0xFF1A73E8),
      glyphTint = Color.White,
      icon = Icons.Rounded.CalendarMonth,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.apps.bard",
      altPackages = listOf("com.google.android.apps.gemini"),
      label = "Gemini",
      keywords = listOf("gemini", "bard"),
      topColor = Color(0xFF4C8DF6),
      bottomColor = Color(0xFF9B6BFF),
      glyphTint = Color.White,
      icon = Icons.Rounded.AutoAwesome,
    ),
    GoogleSuiteAppSpec(
      primaryPackage = "com.google.android.contacts",
      altPackages = listOf("com.android.contacts"),
      label = "Contacts",
      keywords = listOf("contacts"),
      topColor = Color(0xFF1A73E8),
      bottomColor = Color(0xFF0D47A1),
      glyphTint = Color.White,
      icon = Icons.Rounded.Contacts,
    ),
  )

/**
 * Resolves a crisp 9-slot 3×3 grid for the default Google folder, pairing real installed Google
 * apps with built-in fallback badges for any Google app not present on the current device.
 */
fun resolveGoogleFolderSlots(installedApps: List<AppEntry>): List<GoogleFolderSlot> {
  val usedPackages = HashSet<String>()
  val slots = ArrayList<GoogleFolderSlot>(9)

  // First honor any exact matches from the 9-app Google catalog in curated order.
  for (spec in GoogleSuiteCatalog) {
    val match =
      installedApps.firstOrNull { app ->
        app.packageName !in usedPackages &&
          (app.packageName in spec.allPackages ||
            spec.keywords.any { kw -> app.searchKey == kw || app.searchKey.startsWith("$kw ") })
      }
    if (match != null) {
      usedPackages.add(match.packageName)
      slots.add(GoogleFolderSlot.Installed(match))
    } else {
      slots.add(GoogleFolderSlot.Fallback(spec))
    }
  }

  // If the user manually added extra apps into the Google folder, swap them into fallback slots.
  val extras = installedApps.filter { it.packageName !in usedPackages }
  for (extra in extras) {
    val fallbackIdx = slots.indexOfFirst { it is GoogleFolderSlot.Fallback }
    if (fallbackIdx >= 0) {
      slots[fallbackIdx] = GoogleFolderSlot.Installed(extra)
    } else {
      break
    }
  }

  return slots.take(9)
}

/** Crisp mini squircle fallback badge used inside the 3×3 Google folder preview and expanded card. */
@Composable
fun GoogleFallbackBadge(
  spec: GoogleSuiteAppSpec,
  size: Dp,
  modifier: Modifier = Modifier,
  elevatedShadow: Boolean = false,
) {
  val shape = RoundedCornerShape(size * 0.25f)
  val borderWidth = if (size >= 40.dp) 0.85.dp else 0.45.dp
  Box(
    modifier =
      modifier
        .size(size)
        .let { base ->
          if (elevatedShadow) {
            base.shadow(
              elevation = 10.dp,
              shape = shape,
              ambientColor = spec.bottomColor.copy(alpha = 0.45f),
              spotColor = spec.topColor.copy(alpha = 0.35f),
            )
          } else {
            base
          }
        }
        .clip(shape)
        .background(Brush.linearGradient(colors = listOf(spec.topColor, spec.bottomColor)))
        .background(
          Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.28f),
            0.42f to Color.Transparent,
            1.0f to Color.Black.copy(alpha = 0.14f),
          ),
        )
        .border(
          width = borderWidth,
          color = Color.White.copy(alpha = 0.42f),
          shape = shape,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (spec.isGoogleG) {
      Canvas(modifier = Modifier.fillMaxSize(0.62f)) {
        val stroke = this.size.minDimension * 0.22f
        val inset = stroke * 0.5f
        val arcSize = androidx.compose.ui.geometry.Size(this.size.width - stroke, this.size.height - stroke)
        val topLeft = Offset(inset, inset)
        // Iconic 4-color Google "G" arc + bar.
        drawArc(
          color = Color(0xFFEA4335),
          startAngle = -140f,
          sweepAngle = 105f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
          color = Color(0xFFFBBC05),
          startAngle = 135f,
          sweepAngle = 85f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
          color = Color(0xFF34A853),
          startAngle = 45f,
          sweepAngle = 90f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
          color = Color(0xFF4285F4),
          startAngle = -10f,
          sweepAngle = 55f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawLine(
          color = Color(0xFF4285F4),
          start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
          end = Offset(this.size.width - inset * 0.5f, this.size.height * 0.50f),
          strokeWidth = stroke * 0.92f,
          cap = StrokeCap.Butt,
        )
      }
    } else {
      Icon(
        imageVector = spec.icon,
        contentDescription = null,
        tint = spec.glyphTint,
        modifier = Modifier.size(size * 0.58f),
      )
    }
  }
}

/** Interactive fallback tile rendered inside the expanded Google folder when an app isn't installed. */
@Composable
fun GoogleFallbackTile(
  spec: GoogleSuiteAppSpec,
  iconSize: Dp,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val context = LocalContext.current
  val touchState = rememberLiquidTouchGlassState(maxTiltDegrees = 6.5f)
  val unavailableMessage = stringResource(R.string.google_app_install_unavailable, spec.label)

  Column(
    modifier =
      modifier
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { openGoogleAppStoreListing(context, spec.primaryPackage, unavailableMessage) },
        )
        .padding(vertical = 6.dp, horizontal = 4.dp)
        .semantics { contentDescription = spec.label },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.liquidTouchPointerObserver(touchState)
          .liquidTouchTiltTransform(
            state = touchState,
            scale = { touchState.pressScale.value },
            translationYDp = { 0f },
          )
          .liquidTouchOuterGlow(state = touchState, glass = glass),
    ) {
      GoogleFallbackBadge(
        spec = spec,
        size = iconSize,
        elevatedShadow = true,
        modifier =
          Modifier.liquidTouchGlassOverlay(
            state = touchState,
            glass = glass,
            shape = RoundedCornerShape(iconSize * 0.25f),
          ),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = spec.label,
      style = MaterialTheme.typography.labelMedium,
      color = glass.textPrimary.copy(alpha = 0.88f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

private fun openGoogleAppStoreListing(context: Context, packageName: String, fallbackMsg: String) {
  val marketIntent =
    Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  val webIntent =
    Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  val launched =
    runCatching { context.startActivity(marketIntent) }.isSuccess ||
      runCatching { context.startActivity(webIntent) }.isSuccess
  if (!launched) {
    Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
  }
}
