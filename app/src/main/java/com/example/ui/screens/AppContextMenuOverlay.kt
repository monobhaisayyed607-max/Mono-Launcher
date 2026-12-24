package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dock
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.ContextMenuRequest
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.StyledAppIconBadge
import com.example.ui.theme.MonoGlass

/**
 * Floating 3D Liquid Glass popup menu triggered by long-pressing any app icon in the Dock,
 * pinned Home pages, or Smart App Drawer.
 */
@Composable
fun AppContextMenuOverlay(
  request: ContextMenuRequest?,
  dockPackages: List<String>,
  pinnedPackages: List<String>,
  onDismiss: () -> Unit,
  onLaunch: (AppEntry) -> Unit,
  onAppInfo: (AppEntry) -> Unit,
  onToggleDock: (AppEntry) -> Unit,
  onTogglePin: (AppEntry) -> Unit,
  onUninstall: (AppEntry) -> Unit,
) {
  val glass = MonoGlass

  AnimatedVisibility(
    visible = request != null,
    enter = fadeIn(animationSpec = MonoMotion.SpotlightSpring),
    exit = fadeOut(animationSpec = MonoMotion.SpotlightSpring),
  ) {
    val activeRequest = request ?: return@AnimatedVisibility
    val app = activeRequest.app
    val isInDock = app.packageName in dockPackages
    val isPinned = app.packageName in pinnedPackages

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      contentAlignment = Alignment.Center,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 320.dp)
            .padding(horizontal = 24.dp)
            .animateEnterExit(
              enter = scaleIn(initialScale = 0.86f, animationSpec = MonoMotion.SpotlightSpring),
              exit = scaleOut(targetScale = 0.90f, animationSpec = MonoMotion.SpotlightSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            )
            .testTag("app_context_menu"),
        shape = RoundedCornerShape(28.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 26.dp,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(Color(0xFF0C121E).copy(alpha = 0.84f))
              .padding(vertical = 10.dp),
        ) {
          // App identity header.
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StyledAppIconBadge(
              icon = app.icon,
              size = 44.dp,
              packageName = app.packageName,
              label = app.label,
              elevatedShadow = false,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
          Spacer(modifier = Modifier.height(4.dp))

          ContextMenuActionRow(
            icon = Icons.AutoMirrored.Outlined.OpenInNew,
            label = stringResource(R.string.menu_launch),
            tint = glass.accentCyan,
            onClick = { onLaunch(app) },
            testTag = "menu_action_open",
          )

          ContextMenuActionRow(
            icon = Icons.Outlined.Info,
            label = stringResource(R.string.menu_app_info),
            tint = glass.textPrimary,
            onClick = { onAppInfo(app) },
            testTag = "menu_action_app_info",
          )

          ContextMenuActionRow(
            icon = Icons.Outlined.Dock,
            label =
              stringResource(
                if (isInDock) R.string.menu_remove_from_dock else R.string.menu_add_to_dock,
              ),
            tint = glass.textPrimary,
            onClick = { onToggleDock(app) },
            testTag = "menu_action_dock",
          )

          ContextMenuActionRow(
            icon = Icons.Outlined.PushPin,
            label =
              stringResource(
                if (isPinned) R.string.menu_unpin_from_home else R.string.menu_pin_to_home,
              ),
            tint = glass.textPrimary,
            onClick = { onTogglePin(app) },
            testTag = "menu_action_pin",
          )

          if (app.canUninstall) {
            HorizontalDivider(
              color = glass.dividerColor,
              thickness = 0.75.dp,
              modifier = Modifier.padding(vertical = 4.dp),
            )
            ContextMenuActionRow(
              icon = Icons.Outlined.DeleteOutline,
              label = stringResource(R.string.menu_uninstall),
              tint = glass.destructiveColor,
              onClick = { onUninstall(app) },
              testTag = "menu_action_uninstall",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ContextMenuActionRow(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 2.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
          onClick = onClick,
        )
        .padding(horizontal = 14.dp, vertical = 13.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(21.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
      color = tint,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
