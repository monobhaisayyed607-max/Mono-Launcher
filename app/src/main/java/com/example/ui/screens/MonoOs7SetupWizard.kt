package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.QuickActionSystemState
import com.example.ui.components.MonoOs7AuroraMeshBackdrop
import com.example.ui.components.MonoOs7FloatSpring
import com.example.ui.components.MonoOs7Palette
import com.example.ui.components.MonoOs7StepProgressBar
import com.example.ui.components.SetupAppearanceStep
import com.example.ui.components.SetupCompleteStep
import com.example.ui.components.SetupLanguageStep
import com.example.ui.components.SetupMonoAiStep
import com.example.ui.components.SetupRegionStep
import com.example.ui.components.SetupSecurityStep
import com.example.ui.components.SetupTermsStep
import com.example.ui.components.SetupWelcomeStep
import com.example.ui.components.SetupWifiStep
import androidx.compose.animation.core.spring

private const val TOTAL_SETUP_STEPS = 9
private val OPTIONAL_SKIP_STEPS = setOf(4, 5, 6) // Steps 5 (Wi-Fi), 6 (Security), 7 (Mono AI Chat)

/**
 * Full-colour, iOS-inspired 9-step "MonoOS 7" First-Time System Setup Wizard.
 * Features a live animated aurora mesh gradient backdrop, glowing 3D specular orb, hardware-
 * accelerated spring horizontal transitions, Back + contextual Skip navigation, persisted
 * Language & Region choices, preview-only Step 4 appearance showcase, real Android shortcuts,
 * and a spring zoom-in transition into the live Home Screen upon completion.
 */
@Composable
fun MonoOs7SetupWizard(
  visible: Boolean,
  isReplay: Boolean,
  selectedLanguage: String,
  selectedRegion: String,
  quickActionState: QuickActionSystemState,
  isMonoAiInstalled: Boolean,
  onSelectLanguage: (String) -> Unit,
  onSelectRegion: (String) -> Unit,
  onOpenWifiPanel: () -> Unit,
  onOpenSecuritySettings: () -> Unit,
  onOpenLocationSettings: () -> Unit,
  onConnectMonoAi: () -> Unit,
  onCompleteSetup: () -> Unit,
  onDismissReplay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentStep by remember(visible) { mutableIntStateOf(0) }
  var previewFullColor by remember(visible) { mutableStateOf(true) }
  var previewIslandEnabled by remember(visible) { mutableStateOf(true) }

  if (visible) {
    BackHandler {
      when {
        currentStep > 0 -> currentStep -= 1
        isReplay -> onDismissReplay()
      }
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(animationSpec = MonoOs7FloatSpring) +
        scaleIn(initialScale = 0.96f, animationSpec = MonoOs7FloatSpring),
    exit =
      fadeOut(animationSpec = MonoOs7FloatSpring) +
        scaleOut(targetScale = 1.12f, animationSpec = MonoOs7FloatSpring),
    modifier = modifier.fillMaxSize().zIndex(80f),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .testTag("monoos7_setup_wizard"),
    ) {
      MonoOs7AuroraMeshBackdrop(fullColorIntensity = previewFullColor)

      Column(
        modifier =
          Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 8.dp),
      ) {
        // Top floating header: Back button + 9-step liquid capsule progress + Skip on optional steps.
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (currentStep > 0 || isReplay) {
            IconButton(
              onClick = {
                if (currentStep > 0) currentStep -= 1 else onDismissReplay()
              },
              modifier = Modifier.testTag("monoos7_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.monoos7_back_cd),
                tint = MonoOs7Palette.InkPrimary,
              )
            }
          } else {
            Spacer(modifier = Modifier.width(48.dp))
          }

          MonoOs7StepProgressBar(
            currentStep = currentStep,
            totalSteps = TOTAL_SETUP_STEPS,
            modifier = Modifier.weight(1f),
          )

          if (currentStep in OPTIONAL_SKIP_STEPS) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.14f))
                  .border(0.75.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                  .clickable { currentStep = (currentStep + 1).coerceAtMost(TOTAL_SETUP_STEPS - 1) }
                  .padding(horizontal = 12.dp, vertical = 6.dp)
                  .testTag("monoos7_skip_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.monoos7_skip),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MonoOs7Palette.InkPrimary,
              )
            }
          } else {
            Spacer(modifier = Modifier.width(48.dp))
          }
        }

        // Direction-aware hardware-accelerated horizontal slide transition between steps.
        AnimatedContent(
          targetState = currentStep,
          transitionSpec = {
            val forward = targetState >= initialState
            val slideSpec = spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.86f, stiffness = 3200f)
            (fadeIn(MonoOs7FloatSpring) +
              slideInHorizontally(slideSpec) { w -> if (forward) w / 4 else -w / 4 })
              .togetherWith(
                fadeOut(MonoOs7FloatSpring) +
                  slideOutHorizontally(slideSpec) { w -> if (forward) -w / 4 else w / 4 },
              )
          },
          label = "monoos7_step_transition",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { step ->
          when (step) {
            0 -> SetupWelcomeStep(onGetStarted = { currentStep = 1 })
            1 ->
              SetupLanguageStep(
                selectedLanguage = selectedLanguage,
                onSelectLanguage = onSelectLanguage,
                onContinue = { currentStep = 2 },
              )
            2 ->
              SetupRegionStep(
                selectedRegion = selectedRegion,
                onSelectRegion = onSelectRegion,
                onContinue = { currentStep = 3 },
              )
            3 ->
              SetupAppearanceStep(
                previewFullColor = previewFullColor,
                previewIslandEnabled = previewIslandEnabled,
                onToggleFullColor = { previewFullColor = it },
                onToggleIslandPreview = { previewIslandEnabled = it },
                onContinue = { currentStep = 4 },
              )
            4 ->
              SetupWifiStep(
                quickActionState = quickActionState,
                onOpenWifiPanel = onOpenWifiPanel,
                onContinue = { currentStep = 5 },
              )
            5 ->
              SetupSecurityStep(
                onOpenSecuritySettings = onOpenSecuritySettings,
                onOpenLocationSettings = onOpenLocationSettings,
                onContinue = { currentStep = 6 },
              )
            6 ->
              SetupMonoAiStep(
                isInstalled = isMonoAiInstalled,
                onConnectMonoAi = onConnectMonoAi,
                onContinue = { currentStep = 7 },
              )
            7 -> SetupTermsStep(onAgree = { currentStep = 8 })
            else ->
              SetupCompleteStep(
                selectedLanguage = selectedLanguage,
                selectedRegion = selectedRegion,
                onEnterHome = onCompleteSetup,
              )
          }
        }
      }
    }
  }
}
