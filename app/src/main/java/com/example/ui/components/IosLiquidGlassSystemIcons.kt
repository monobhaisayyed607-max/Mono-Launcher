package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// 9. Files / Folder — luminous white squircle with vibrant blue 3D folder icon.
@Composable
internal fun FilesIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF0F5FC))),
    )

    // Back folder silhouette with left tab.
    val backTab =
      Path().apply {
        moveTo(w * 0.16f, h * 0.34f)
        cubicTo(w * 0.16f, h * 0.27f, w * 0.20f, h * 0.24f, w * 0.26f, h * 0.24f)
        lineTo(w * 0.40f, h * 0.24f)
        cubicTo(w * 0.44f, h * 0.24f, w * 0.46f, h * 0.27f, w * 0.49f, h * 0.31f)
        lineTo(w * 0.76f, h * 0.31f)
        cubicTo(w * 0.81f, h * 0.31f, w * 0.84f, h * 0.35f, w * 0.84f, h * 0.40f)
        lineTo(w * 0.84f, h * 0.70f)
        cubicTo(w * 0.84f, h * 0.75f, w * 0.80f, h * 0.78f, w * 0.75f, h * 0.78f)
        lineTo(w * 0.25f, h * 0.78f)
        cubicTo(w * 0.20f, h * 0.78f, w * 0.16f, h * 0.75f, w * 0.16f, h * 0.70f)
        close()
      }
    // Soft ambient shadow under folder.
    withTransform({ translate(top = h * 0.03f) }) {
      drawPath(backTab, color = Color(0xFF0A3A8A).copy(alpha = 0.20f))
    }
    drawPath(
      backTab,
      brush = Brush.verticalGradient(listOf(Color(0xFF1982FF), Color(0xFF0B62E6))),
    )

    // Luminous front flap with crisp 3D upper bevel lip.
    drawRoundRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF5DC4FF),
          0.45f to Color(0xFF2896FF),
          1.0f to Color(0xFF0E6DF0),
        ),
      topLeft = Offset(w * 0.16f, h * 0.37f),
      size = Size(w * 0.68f, h * 0.41f),
      cornerRadius = CornerRadius(w * 0.085f, w * 0.085f),
    )
    // Inner paper edge peek line.
    drawLine(
      color = Color.White.copy(alpha = 0.56f),
      start = Offset(w * 0.22f, h * 0.382f),
      end = Offset(w * 0.78f, h * 0.382f),
      strokeWidth = h * 0.016f,
      cap = StrokeCap.Round,
    )
  }
}

// 10. Music — rich pink-red gradient squircle with crisp white double musical note.
@Composable
internal fun MusicIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFFFF647F),
          0.48f to Color(0xFFFA2D48),
          1.0f to Color(0xFFD6133B),
        ),
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
          center = Offset(w * 0.52f, h * 0.34f),
          radius = w * 0.55f,
        ),
      radius = w * 0.55f,
      center = Offset(w * 0.52f, h * 0.34f),
    )

    val notePath = buildMusicNotePath(w, h)
    withTransform({ translate(top = h * 0.025f) }) {
      drawPath(notePath, color = Color(0xFF6B061D).copy(alpha = 0.28f))
    }
    drawPath(
      notePath,
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFEEF1))),
    )
  }
}

private fun buildMusicNotePath(w: Float, h: Float): Path =
  Path().apply {
    // Top angled beam bar.
    moveTo(w * 0.38f, h * 0.27f)
    lineTo(w * 0.74f, h * 0.20f)
    lineTo(w * 0.74f, h * 0.30f)
    lineTo(w * 0.38f, h * 0.37f)
    close()
    // Left stem.
    addRect(Rect(w * 0.38f, h * 0.27f, w * 0.45f, h * 0.68f))
    // Right stem.
    addRect(Rect(w * 0.67f, h * 0.21f, w * 0.74f, h * 0.62f))
    // Left note head oval.
    addOval(Rect(w * 0.23f, h * 0.60f, w * 0.45f, h * 0.77f))
    // Right note head oval.
    addOval(Rect(w * 0.52f, h * 0.54f, w * 0.74f, h * 0.71f))
  }

// 11. Maps — colorful iOS-style map tile with park, roads, river, and blue navigation arrow.
@Composable
internal fun MapsIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    // Clean off-white city base.
    drawRect(color = Color(0xFFF3F1EA))

    // Green park block top-left.
    drawRect(
      color = Color(0xFF7ED975),
      topLeft = Offset(0f, 0f),
      size = Size(w * 0.56f, h * 0.52f),
    )
    // Bright cyan-blue river strip right side.
    drawRect(
      brush = Brush.verticalGradient(listOf(Color(0xFF5FC7FF), Color(0xFF289EFF))),
      topLeft = Offset(w * 0.64f, 0f),
      size = Size(w * 0.36f, h),
    )
    // Pink transit accent lane bottom-left.
    drawRect(
      color = Color(0xFFFF86A6),
      topLeft = Offset(0f, h * 0.62f),
      size = Size(w * 0.58f, h * 0.38f),
    )

    // Crisp white minor street cross lines.
    drawLine(
      color = Color.White,
      start = Offset(0f, h * 0.52f),
      end = Offset(w, h * 0.52f),
      strokeWidth = w * 0.095f,
    )
    drawLine(
      color = Color.White,
      start = Offset(w * 0.58f, 0f),
      end = Offset(w * 0.58f, h),
      strokeWidth = w * 0.11f,
    )
    // Warm golden major highway diagonal across the center.
    drawLine(
      color = Color(0xFFFFD447),
      start = Offset(w * 0.18f, 0f),
      end = Offset(w * 0.44f, h),
      strokeWidth = w * 0.09f,
    )
    // Highway marker red/blue cap dot top.
    drawCircle(
      color = Color(0xFFFF4D4F),
      radius = w * 0.06f,
      center = Offset(w * 0.38f, h * 0.16f),
    )

    // Circular blue GPS navigation medallion.
    val badgeCenter = Offset(w * 0.36f, h * 0.68f)
    drawCircle(color = Color.Black.copy(alpha = 0.22f), radius = w * 0.205f, center = badgeCenter.copy(y = badgeCenter.y + h * 0.02f))
    drawCircle(color = Color.White, radius = w * 0.20f, center = badgeCenter)
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFF43A4FF), Color(0xFF0070F3))),
      radius = w * 0.172f,
      center = badgeCenter,
    )
    val navArrow =
      Path().apply {
        moveTo(badgeCenter.x, badgeCenter.y - w * 0.095f)
        lineTo(badgeCenter.x + w * 0.075f, badgeCenter.y + w * 0.08f)
        lineTo(badgeCenter.x, badgeCenter.y + w * 0.042f)
        lineTo(badgeCenter.x - w * 0.075f, badgeCenter.y + w * 0.08f)
        close()
      }
    drawPath(navArrow, color = Color.White)
  }
}

// 12. Contacts — warm soft-stone address book with colorful right-edge tabs & profile silhouette.
@Composable
internal fun ContactsIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(listOf(Color(0xFFEBE8E0), Color(0xFFD5D0C6))),
    )

    // Four vibrant right-edge alphabetical index tabs.
    val tabs =
      listOf(
        Color(0xFF3DA5FF),
        Color(0xFF4CD964),
        Color(0xFFFF9500),
        Color(0xFF9C9890),
      )
    val tabH = h / tabs.size
    tabs.forEachIndexed { idx, color ->
      drawRect(
        color = color,
        topLeft = Offset(w * 0.855f, idx * tabH),
        size = Size(w * 0.145f, tabH),
      )
    }
    // Crisp seam shadow between card and tabs.
    drawLine(
      color = Color.Black.copy(alpha = 0.14f),
      start = Offset(w * 0.855f, 0f),
      end = Offset(w * 0.855f, h),
      strokeWidth = w * 0.015f,
    )

    // Recessed circular portrait plate.
    val cx = w * 0.435f
    val cy = h * 0.50f
    drawCircle(
      color = Color(0xFFC4BEB3),
      radius = w * 0.285f,
      center = Offset(cx, cy),
      style = Stroke(width = w * 0.025f),
    )
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFFD5D0C6), Color(0xFFB7B0A4))),
      radius = w * 0.275f,
      center = Offset(cx, cy),
    )
    // Crisp minimalist head + shoulders silhouette.
    drawCircle(
      color = Color(0xFF7D776E),
      radius = w * 0.10f,
      center = Offset(cx, cy - h * 0.07f),
    )
    val shoulders =
      Path().apply {
        addArc(
          oval = Rect(cx - w * 0.19f, cy + h * 0.045f, cx + w * 0.19f, cy + h * 0.34f),
          startAngleDegrees = 180f,
          sweepAngleDegrees = 180f,
        )
        close()
      }
    drawPath(shoulders, color = Color(0xFF7D776E))
  }
}

// 13. Calculator — sleek dark calculator chassis with dark screen & white/orange rounded keypad.
@Composable
internal fun CalculatorIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    // Soft metallic silver backdrop like iOS 18 icon preview.
    drawRect(
      brush = Brush.verticalGradient(listOf(Color(0xFFEFF1F5), Color(0xFFCDD3DC))),
    )

    // Inner dark rounded calculator body.
    val bodyLeft = w * 0.23f
    val bodyTop = h * 0.14f
    val bodyW = w * 0.54f
    val bodyH = h * 0.72f
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.20f),
      topLeft = Offset(bodyLeft, bodyTop + h * 0.02f),
      size = Size(bodyW, bodyH),
      cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
    )
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(Color(0xFF33363D), Color(0xFF1A1C21))),
      topLeft = Offset(bodyLeft, bodyTop),
      size = Size(bodyW, bodyH),
      cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
    )

    // Digital readout screen bar.
    drawRoundRect(
      color = Color(0xFF0E1014),
      topLeft = Offset(bodyLeft + bodyW * 0.10f, bodyTop + bodyH * 0.10f),
      size = Size(bodyW * 0.80f, bodyH * 0.20f),
      cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
    )

    // 3x3 rounded buttons + bright orange accent operator column.
    val cols = 3
    val rows = 3
    val gridLeft = bodyLeft + bodyW * 0.10f
    val gridTop = bodyTop + bodyH * 0.37f
    val gridW = bodyW * 0.80f
    val gridH = bodyH * 0.54f
    val gap = bodyW * 0.065f
    val cellW = (gridW - gap * (cols - 1)) / cols
    val cellH = (gridH - gap * (rows - 1)) / rows

    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val isAccent = c == cols - 1
        val bx = gridLeft + c * (cellW + gap)
        val by = gridTop + r * (cellH + gap)
        if (isAccent && r == rows - 1) {
          // Tall bright orange "=" button merged vertically feel.
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB340), Color(0xFFFF9500))),
            topLeft = Offset(bx, by),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(cellW * 0.42f, cellW * 0.42f),
          )
        } else {
          drawRoundRect(
            color = if (isAccent) Color(0xFFFF9500) else Color(0xFFE5E7EB),
            topLeft = Offset(bx, by),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(cellW * 0.45f, cellW * 0.45f),
          )
        }
      }
    }
  }
}

// 14. Mail — sky-to-royal blue gradient squircle with crisp white 3D envelope.
@Composable
internal fun MailIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFF42C4FF),
          0.45f to Color(0xFF1A8CFF),
          1.0f to Color(0xFF0C5DE6),
        ),
    )

    val envRect = RoundRect(
      left = w * 0.16f,
      top = h * 0.27f,
      right = w * 0.84f,
      bottom = h * 0.74f,
      cornerRadius = CornerRadius(w * 0.065f, w * 0.065f),
    )
    val envPath = Path().apply { addRoundRect(envRect) }
    withTransform({ translate(top = h * 0.025f) }) {
      drawPath(envPath, color = Color(0xFF073B99).copy(alpha = 0.28f))
    }
    drawPath(
      envPath,
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFEAF3FF))),
    )

    // Subtle crisp blue inner fold seams.
    val foldColor = Color(0xFF1985FF).copy(alpha = 0.34f)
    val seamStroke = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
    drawLine(
      color = foldColor,
      start = Offset(w * 0.18f, h * 0.71f),
      end = Offset(w * 0.42f, h * 0.50f),
      strokeWidth = w * 0.022f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = foldColor,
      start = Offset(w * 0.82f, h * 0.71f),
      end = Offset(w * 0.58f, h * 0.50f),
      strokeWidth = w * 0.022f,
      cap = StrokeCap.Round,
    )
    val topFlap =
      Path().apply {
        moveTo(w * 0.17f, h * 0.30f)
        lineTo(w * 0.50f, h * 0.55f)
        lineTo(w * 0.83f, h * 0.30f)
      }
    drawPath(topFlap, color = Color(0xFF1A8CFF).copy(alpha = 0.60f), style = seamStroke)
  }
}

// 15. Notes — pure white lined notepad with vivid yellow header band & subtle perforation edge.
@Composable
internal fun NotesIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawRect(
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F7FA))),
    )
    // Vibrant yellow notepad top header.
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFFFFDE4A),
          1.0f to Color(0xFFF7BC00),
        ),
      topLeft = Offset.Zero,
      size = Size(w, h * 0.285f),
    )
    // Subtle dotted tear seam below header.
    val dots = 10
    for (i in 0 until dots) {
      val dx = w * (0.08f + i * (0.84f / (dots - 1)))
      drawCircle(
        color = Color(0xFFC5C9D3),
        radius = w * 0.014f,
        center = Offset(dx, h * 0.315f),
      )
    }
    // Clean horizontal ruled writing lines.
    val lineColor = Color(0xFFE0E4EC)
    listOf(0.47f, 0.63f, 0.79f).forEach { yFrac ->
      drawLine(
        color = lineColor,
        start = Offset(0f, h * yFrac),
        end = Offset(w, h * yFrac),
        strokeWidth = h * 0.018f,
      )
    }
  }
}

// 16. Browser / Safari — luminous white squircle with sky-blue compass dial & red/white needle.
@Composable
internal fun BrowserIosIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val center = Offset(cx, cy)

    drawRect(
      brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF2F5FA))),
    )

    val dialR = w * 0.41f
    drawCircle(
      brush =
        Brush.radialGradient(
          0.0f to Color(0xFF45C7FF),
          0.62f to Color(0xFF1A8CFF),
          1.0f to Color(0xFF0A5FE0),
          center = Offset(cx - dialR * 0.12f, cy - dialR * 0.16f),
          radius = dialR * 1.18f,
        ),
      radius = dialR,
      center = center,
    )

    // White radial degree ticks around compass perimeter.
    val tickCount = 24
    for (i in 0 until tickCount) {
      val rad = (i * (360.0 / tickCount)) * (PI / 180.0)
      val isMajor = i % 2 == 0
      val inner = dialR * (if (isMajor) 0.76f else 0.83f)
      val outer = dialR * 0.93f
      drawLine(
        color = Color.White.copy(alpha = if (isMajor) 0.92f else 0.62f),
        start = Offset(cx + (cos(rad) * inner).toFloat(), cy + (sin(rad) * inner).toFloat()),
        end = Offset(cx + (cos(rad) * outer).toFloat(), cy + (sin(rad) * outer).toFloat()),
        strokeWidth = if (isMajor) w * 0.017f else w * 0.011f,
        cap = StrokeCap.Round,
      )
    }

    // Diagonal 3D red/white compass needle tilted 42°.
    rotate(degrees = 42f, pivot = center) {
      val halfW = w * 0.068f
      val tipY = cy - dialR * 0.76f
      val tailY = cy + dialR * 0.76f

      val shadowNeedle =
        Path().apply {
          moveTo(cx, tipY + h * 0.025f)
          lineTo(cx + halfW, cy + h * 0.025f)
          lineTo(cx, tailY + h * 0.025f)
          lineTo(cx - halfW, cy + h * 0.025f)
          close()
        }
      drawPath(shadowNeedle, color = Color(0xFF063280).copy(alpha = 0.28f))

      val northHalf =
        Path().apply {
          moveTo(cx, tipY)
          lineTo(cx + halfW, cy)
          lineTo(cx - halfW, cy)
          close()
        }
      drawPath(
        northHalf,
        brush = Brush.horizontalGradient(listOf(Color(0xFFFF5E54), Color(0xFFE62019))),
      )

      val southHalf =
        Path().apply {
          moveTo(cx, tailY)
          lineTo(cx + halfW, cy)
          lineTo(cx - halfW, cy)
          close()
        }
      drawPath(
        southHalf,
        brush = Brush.horizontalGradient(listOf(Color.White, Color(0xFFD8E1EC))),
      )
    }
  }
}
