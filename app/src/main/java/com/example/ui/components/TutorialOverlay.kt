package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WareBahOrange
import com.example.ui.theme.WareBahSkyContainer

private enum class ArrowDirection {
    UP,
    DOWN
}

private data class TutorialStepSpec(
    val stepNumber: Int,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val arrowDirection: ArrowDirection,
    val isCircularSpotlight: Boolean
)

/**
 * Pure Jetpack Compose 3-step on-screen tutorial overlay.
 * Renders a 65% black scrim that consumes background taps, punches a clean spotlight cutout
 * around the active UI target, and displays a crisp white rounded tooltip card with a pointer arrow.
 */
@Composable
fun WareBahTutorialOverlay(
    stepIndex: Int,
    scanOrbBounds: Rect?,
    manualPriceBounds: Rect?,
    bukuAuditBounds: Rect?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current
    val density = LocalDensity.current
    val clampedStep = stepIndex.coerceIn(0, 2)

    val steps = listOf(
        TutorialStepSpec(
            stepNumber = 1,
            title = strings.tutorialStep1Title,
            body = strings.tutorialStep1Body,
            icon = Icons.Filled.QrCodeScanner,
            iconTint = WareBahOrange,
            iconBg = WareBahOrange.copy(alpha = 0.14f),
            arrowDirection = ArrowDirection.DOWN,
            isCircularSpotlight = true
        ),
        TutorialStepSpec(
            stepNumber = 2,
            title = strings.tutorialStep2Title,
            body = strings.tutorialStep2Body,
            icon = Icons.Filled.Calculate,
            iconTint = WareBahNavy,
            iconBg = WareBahSkyContainer,
            arrowDirection = ArrowDirection.UP,
            isCircularSpotlight = false
        ),
        TutorialStepSpec(
            stepNumber = 3,
            title = strings.tutorialStep3Title,
            body = strings.tutorialStep3Body,
            icon = Icons.Filled.MenuBook,
            iconTint = WareBahOceanBlue,
            iconBg = WareBahSkyContainer,
            arrowDirection = ArrowDirection.DOWN,
            isCircularSpotlight = false
        )
    )
    val activeStep = steps[clampedStep]

    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
            .testTag("warebah_tutorial_overlay")
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }

        val rawTargetRect = when (clampedStep) {
            0 -> scanOrbBounds
            1 -> manualPriceBounds
            else -> bukuAuditBounds
        }
        val localTargetRect = rawTargetRect?.translate(-overlayOriginInRoot)

        // 65% black scrim that consumes taps, with crisp spotlight cutout & highlight ring over the active target
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                }
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.65f))

            if (localTargetRect != null && localTargetRect.width > 0f && localTargetRect.height > 0f) {
                if (activeStep.isCircularSpotlight) {
                    val pad = 6.dp.toPx()
                    val radius = (maxOf(localTargetRect.width, localTargetRect.height) / 2f) + pad
                    val center = localTargetRect.center

                    drawCircle(
                        color = Color.Transparent,
                        radius = radius,
                        center = center,
                        blendMode = BlendMode.Clear
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.92f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                } else {
                    val pad = if (clampedStep == 1) 5.dp.toPx() else 4.dp.toPx()
                    val corner = if (clampedStep == 1) 15.dp.toPx() else 26.dp.toPx()
                    val left = localTargetRect.left - pad
                    val top = localTargetRect.top - pad
                    val width = localTargetRect.width + pad * 2f
                    val height = localTargetRect.height + pad * 2f

                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(left, top),
                        size = Size(width, height),
                        cornerRadius = CornerRadius(corner, corner),
                        blendMode = BlendMode.Clear
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.92f),
                        topLeft = Offset(left, top),
                        size = Size(width, height),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        // Compute tooltip horizontal placement and pointer arrow X relative to the card
        val horizontalMarginDp = 16.dp
        val cardWidthDp = minOf(maxWidth - horizontalMarginDp * 2, 340.dp)
        val cardWidthPx = with(density) { cardWidthDp.toPx() }
        val horizontalMarginPx = with(density) { horizontalMarginDp.toPx() }

        val targetCenterX = localTargetRect?.center?.x ?: when (clampedStep) {
            0 -> containerWidthPx * 0.50f
            1 -> containerWidthPx * 0.80f
            else -> containerWidthPx * 0.78f
        }

        val maxCardStartPx = (containerWidthPx - cardWidthPx - horizontalMarginPx).coerceAtLeast(horizontalMarginPx)
        val cardStartPx = (targetCenterX - cardWidthPx / 2f).coerceIn(horizontalMarginPx, maxCardStartPx)
        val cardStartDp = with(density) { cardStartPx.toDp() }

        val arrowWidthDp = 16.dp
        val arrowHeightDp = 9.dp
        val arrowEdgeInsetPx = with(density) { 26.dp.toPx() }
        val arrowTipOffsetInCardPx = (targetCenterX - cardStartPx)
            .coerceIn(arrowEdgeInsetPx, (cardWidthPx - arrowEdgeInsetPx).coerceAtLeast(arrowEdgeInsetPx))
        val arrowTipOffsetInCardDp = with(density) { arrowTipOffsetInCardPx.toDp() }

        // Anchor above the target (Steps 1 & 3) or below the target (Step 2)
        val spotlightGapPx = with(density) { 12.dp.toPx() }
        val cardModifier = when (activeStep.arrowDirection) {
            ArrowDirection.DOWN -> {
                val bottomPaddingPx = if (localTargetRect != null) {
                    val spotlightPad = if (activeStep.isCircularSpotlight) {
                        with(density) { 6.dp.toPx() }
                    } else {
                        with(density) { 4.dp.toPx() }
                    }
                    val spotlightTop = if (activeStep.isCircularSpotlight) {
                        localTargetRect.center.y - (maxOf(localTargetRect.width, localTargetRect.height) / 2f) - spotlightPad
                    } else {
                        localTargetRect.top - spotlightPad
                    }
                    (containerHeightPx - spotlightTop + spotlightGapPx)
                        .coerceIn(with(density) { 96.dp.toPx() }, containerHeightPx * 0.65f)
                } else {
                    with(density) { if (clampedStep == 0) 136.dp.toPx() else 112.dp.toPx() }
                }
                val bottomPaddingDp = with(density) { bottomPaddingPx.toDp() }
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = cardStartDp, bottom = bottomPaddingDp)
                    .width(cardWidthDp)
            }

            ArrowDirection.UP -> {
                val topPaddingPx = if (localTargetRect != null) {
                    val spotlightBottom = localTargetRect.bottom + with(density) { 5.dp.toPx() }
                    (spotlightBottom + spotlightGapPx)
                        .coerceIn(with(density) { 80.dp.toPx() }, containerHeightPx * 0.62f)
                } else {
                    with(density) { 276.dp.toPx() }
                }
                val topPaddingDp = with(density) { topPaddingPx.toDp() }
                Modifier
                    .align(Alignment.TopStart)
                    .padding(start = cardStartDp, top = topPaddingDp)
                    .width(cardWidthDp)
            }
        }

        Column(
            modifier = cardModifier
        ) {
            if (activeStep.arrowDirection == ArrowDirection.UP) {
                TooltipPointerArrow(
                    pointingUp = true,
                    tipOffsetX = arrowTipOffsetInCardDp,
                    arrowWidth = arrowWidthDp,
                    arrowHeight = arrowHeightDp
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color.Black.copy(alpha = 0.25f),
                        spotColor = Color.Black.copy(alpha = 0.25f)
                    )
                    .testTag("tutorial_tooltip_card"),
                shape = RoundedCornerShape(20.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                AnimatedContent(
                    targetState = activeStep,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(180)) togetherWith
                            fadeOut(animationSpec = tween(120))
                    },
                    label = "tutorial_step_content"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Row: Icon badge + step progress dots + "1/3" pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(step.iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = step.iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(3) { idx ->
                                        val isCurrent = idx == (step.stepNumber - 1)
                                        Box(
                                            modifier = Modifier
                                                .height(6.dp)
                                                .width(if (isCurrent) 18.dp else 6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) WareBahNavy else IosHairlineBorder
                                                )
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = WareBahSkyContainer,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = "${step.stepNumber}/3",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WareBahNavy,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("tutorial_step_indicator")
                                )
                            }
                        }

                        // Step Title & Description
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = WareBahNavy
                            )
                            Text(
                                text = step.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IosSecondaryGray
                            )
                        }

                        // Bottom Controls: Skip (TextButton) + Next / Done (Deep Navy Button)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onSkip,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = IosSecondaryGray
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tutorial_skip_button")
                            ) {
                                Text(
                                    text = strings.tutorialSkip,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = onNext,
                                shape = RoundedCornerShape(12.dp),
                                elevation = cupertinoFlatButtonElevation(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WareBahNavy,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("tutorial_next_button")
                            ) {
                                Text(
                                    text = if (step.stepNumber < 3) {
                                        strings.tutorialNext
                                    } else {
                                        strings.tutorialDone
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (activeStep.arrowDirection == ArrowDirection.DOWN) {
                TooltipPointerArrow(
                    pointingUp = false,
                    tipOffsetX = arrowTipOffsetInCardDp,
                    arrowWidth = arrowWidthDp,
                    arrowHeight = arrowHeightDp
                )
            }
        }
    }
}

@Composable
private fun TooltipPointerArrow(
    pointingUp: Boolean,
    tipOffsetX: Dp,
    arrowWidth: Dp,
    arrowHeight: Dp
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(arrowHeight)
    ) {
        val tipX = tipOffsetX.toPx()
        val halfW = arrowWidth.toPx() / 2f
        val h = size.height
        val path = Path().apply {
            if (pointingUp) {
                moveTo(tipX, 0f)
                lineTo(tipX - halfW, h + 1f)
                lineTo(tipX + halfW, h + 1f)
                close()
            } else {
                moveTo(tipX, h)
                lineTo(tipX - halfW, -1f)
                lineTo(tipX + halfW, -1f)
                close()
            }
        }
        drawPath(path = path, color = PureWhiteCard)
    }
}
