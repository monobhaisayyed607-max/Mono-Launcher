package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.QuickActionSystemState
import com.example.ui.components.MonoOs7AuroraMeshBackdrop
import com.example.ui.components.MonoOs7FloatSpring
import com.example.ui.components.MonoOs7GlassCircleIconButton
import com.example.ui.components.MonoOs7GlassPillChip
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
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val TOTAL_SETUP_STEPS = 9
private val OPTIONAL_SKIP_STEPS = setOf(4, 5, 6) // Steps 5 (Wi-Fi), 6 (Security), 7 (Mono AI Chat)
private val PAGER_SPRING = spring<Float>(dampingRatio = 0.72f, stiffness = 360f)
private val EDGE_BOUNCE_SPRING = spring<Float>(dampingRatio = 0.60f, stiffness = 380f)

/**
 * Full-colour, iOS-inspired 9-step "MonoOS 7" First-Time System Setup Wizard.
 * Features a live animated aurora mesh gradient backdrop, interactive 3D Liquid Glass touch
 * ripples and specular reflections across every control and card, 3D horizontal parallax paging
 * with subtle `rotationY` tilt and elastic overscroll bounce, and a spring zoom-in transition
 * into the live Home Screen upon completion.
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
    val pagerState = rememberPagerState(initialPage = currentStep, pageCount = { TOTAL_SETUP_STEPS })
    val scope = rememberCoroutineScope()
    val edgeOverscrollX = remember { Animatable(0f) }

    // Programmatic Back / Skip / Continue / Get Started drive smooth 3D spring page glide.
    LaunchedEffect(currentStep) {
      if (pagerState.currentPage != currentStep) {
        pagerState.animateScrollToPage(page = currentStep, animationSpec = PAGER_SPRING)
      }
    }

    // Keep currentStep in sync when the user swipes horizontally between steps.
    LaunchedEffect(pagerState) {
      snapshotFlow { pagerState.settledPage }
        .distinctUntilChanged()
        .collect { settled ->
          if (currentStep != settled) currentStep = settled
        }
    }

    // Elastic rubber-band bounce when dragging past Step 0 or Step 8.
    val elasticEdgeConnection =
      remember(scope) {
        object : NestedScrollConnection {
          override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
          ): Offset {
            if (source == NestedScrollSource.UserInput && available.x != 0f) {
              val resistance = 0.28f / (1f + abs(edgeOverscrollX.value) / 90f)
              val next = (edgeOverscrollX.value + available.x * resistance).coerceIn(-110f, 110f)
              scope.launch { edgeOverscrollX.snapTo(next) }
            }
            return Offset.Zero
          }

          override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (edgeOverscrollX.value != 0f) {
              edgeOverscrollX.animateTo(0f, EDGE_BOUNCE_SPRING)
            }
            return Velocity.Zero
          }
        }
      }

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
        // Top floating header: 3D glass Back button + frosted glass progress capsule + Skip chip.
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (currentStep > 0 || isReplay) {
            MonoOs7GlassCircleIconButton(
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
            MonoOs7GlassPillChip(
              label = stringResource(R.string.monoos7_skip),
              accentTint = MonoOs7Palette.InkPrimary,
              onClick = { currentStep = (currentStep + 1).coerceAtMost(TOTAL_SETUP_STEPS - 1) },
              horizontalPadding = 14.dp,
              verticalPadding = 6.dp,
              textStyle = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              modifier = Modifier.testTag("monoos7_skip_button"),
            )
          } else {
            Spacer(modifier = Modifier.width(48.dp))
          }
        }

        // Hardware-accelerated 3D horizontal pager with gentle parallax, rotationY tilt & elastic bounce.
        HorizontalPager(
          state = pagerState,
          flingBehavior = PagerDefaults.flingBehavior(state = pagerState, snapAnimationSpec = PAGER_SPRING),
          beyondViewportPageCount = 1,
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .nestedScroll(elasticEdgeConnection)
              .graphicsLayer {
                translationX = edgeOverscrollX.value
              },
        ) { step ->
          Box(
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer {
                  val signedOffset =
                    ((pagerState.currentPage - step) + pagerState.currentPageOffsetFraction)
                      .coerceIn(-1f, 1f)
                  val absOffset = abs(signedOffset)
                  cameraDistance = 16f * this.density
                  rotationY = signedOffset * -10.5f
                  val depthScale = 1f - absOffset * 0.055f
                  scaleX = depthScale
                  scaleY = depthScale
                  alpha = (1f - absOffset * 0.28f).coerceIn(0.68f, 1f)
                  translationX = signedOffset * (-size.width * 0.055f)
                },
          ) {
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
}
