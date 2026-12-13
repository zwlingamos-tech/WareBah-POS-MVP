package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.IosSwitchGreen
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOrange
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BarcodeScannerDialog(
    onBarcodeScanned: (String) -> Unit,
    onSimulateScan: (() -> Unit)? = null,
    allowContinuousMode: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalWareBahStrings.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isVisible by remember { mutableStateOf(false) }
    var isDismissing by remember { mutableStateOf(false) }
    var isDetectedFlash by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var continuousMode by remember { mutableStateOf(false) }
    var scannedCount by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        isVisible = true
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun dismissWithAnimation() {
        coroutineScope.launch {
            if (isDismissing) return@launch
            isDismissing = true
            torchEnabled = false
            isVisible = false
            delay(155L)
            onDismiss()
        }
    }

    fun triggerDetected(onAction: () -> Unit) {
        coroutineScope.launch {
            if (isDismissing) return@launch
            isDetectedFlash = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scannedCount += 1
            if (continuousMode) {
                onAction()
                delay(240L)
                isDetectedFlash = false
            } else {
                isDismissing = true
                torchEnabled = false
                delay(180L)
                onAction()
                isVisible = false
                delay(155L)
                onDismiss()
            }
        }
    }

    val scanOrbOrigin = remember { TransformOrigin(0.5f, 0.96f) }

    Dialog(
        onDismissRequest = { dismissWithAnimation() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = scaleIn(
                    initialScale = 0.90f,
                    transformOrigin = scanOrbOrigin,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(animationSpec = tween(durationMillis = 200)),
                exit = scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = scanOrbOrigin,
                    animationSpec = tween(durationMillis = 150)
                ) + fadeOut(animationSpec = tween(durationMillis = 150))
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.scannerTitle,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            IconButton(
                                onClick = { dismissWithAnimation() },
                                modifier = Modifier.testTag("scanner_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (hasCameraPermission) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF14111D)),
                                contentAlignment = Alignment.Center
                            ) {
                                CameraXBarcodePreview(
                                    torchEnabled = torchEnabled,
                                    continuousMode = continuousMode,
                                    onBarcodeDetected = { rawValue ->
                                        triggerDetected {
                                            onBarcodeScanned(rawValue)
                                        }
                                    }
                                )

                                // Viewfinder targeting frame with animated scan line and green detection flash
                                ScannerReticleOverlay(
                                    isDetected = isDetectedFlash,
                                    modifier = Modifier
                                        .fillMaxWidth(0.76f)
                                        .height(130.dp)
                                )

                                // Top overlay controls: Scanned count pill (left) + Flashlight toggle (right)
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (continuousMode && scannedCount > 0) {
                                        Surface(
                                            color = IosSwitchGreen.copy(alpha = 0.92f),
                                            shape = CircleShape,
                                            modifier = Modifier.testTag("scanner_count_pill")
                                        ) {
                                            Text(
                                                text = strings.scannerScannedCount(scannedCount),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Surface(
                                        onClick = { torchEnabled = !torchEnabled },
                                        color = if (torchEnabled) WareBahOrange else Color.Black.copy(alpha = 0.62f),
                                        shape = CircleShape,
                                        modifier = Modifier.testTag("scanner_torch_toggle")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (torchEnabled) strings.scannerTorchOn else strings.scannerTorchOff,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 14.dp),
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = strings.scannerHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = strings.cameraPermissionTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.cameraPermissionBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("scanner_grant_camera_button")
                                    ) {
                                        Text(text = strings.grantCameraPermission)
                                    }
                                }
                            }
                        }

                        if (allowContinuousMode) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { continuousMode = !continuousMode },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (continuousMode) WareBahNavy else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (continuousMode) null else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("scanner_continuous_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Repeat,
                                            contentDescription = null,
                                            tint = if (continuousMode) Color.White else WareBahNavy,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.scannerContinuousMode,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (continuousMode) Color.White else WareBahNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (continuousMode) {
                                    Button(
                                        onClick = { dismissWithAnimation() },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = IosSwitchGreen),
                                        modifier = Modifier
                                            .height(46.dp)
                                            .testTag("scanner_done_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.scannerDoneButton,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (onSimulateScan != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    triggerDetected {
                                        onSimulateScan()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("scanner_simulate_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.useSimulateScanInstead,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(
    isDetected: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_reticle_line")
    val scanLineFraction by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isDetected) IosSwitchGreen else WareBahOrange,
        animationSpec = tween(durationMillis = 110),
        label = "reticle_border_color"
    )
    val flashFillColor by animateColorAsState(
        targetValue = if (isDetected) IosSwitchGreen.copy(alpha = 0.22f) else Color.Transparent,
        animationSpec = tween(durationMillis = 110),
        label = "reticle_fill_flash"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isDetected) 3.5.dp else 2.5.dp,
        animationSpec = tween(durationMillis = 110),
        label = "reticle_border_width"
    )

    Surface(
        modifier = modifier,
        color = flashFillColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
        ) {
            val horizontalInset = size.width * 0.08f
            val lineY = size.height * scanLineFraction
            val lineColor = borderColor
            val glowHeight = 14.dp.toPx()

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        lineColor.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    startY = lineY - glowHeight / 2f,
                    endY = lineY + glowHeight / 2f
                ),
                topLeft = Offset(horizontalInset, lineY - glowHeight / 2f),
                size = Size(size.width - horizontalInset * 2f, glowHeight)
            )

            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        lineColor.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.95f),
                        lineColor.copy(alpha = 0.92f),
                        Color.Transparent
                    ),
                    startX = horizontalInset,
                    endX = size.width - horizontalInset
                ),
                start = Offset(horizontalInset, lineY),
                end = Offset(size.width - horizontalInset, lineY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CameraXBarcodePreview(
    torchEnabled: Boolean,
    continuousMode: Boolean,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraUnavailableText = LocalWareBahStrings.current.cameraUnavailableError
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    val hasEmitted = remember { AtomicBoolean(false) }
    val lastEmitMs = remember { AtomicLong(0L) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val latestContinuous by rememberUpdatedState(continuousMode)
    val latestOnDetected by rememberUpdatedState(onBarcodeDetected)

    LaunchedEffect(boundCamera, torchEnabled) {
        boundCamera?.cameraControl?.enableTorch(torchEnabled)
    }

    DisposableEffect(Unit) {
        onDispose {
            boundCamera?.cameraControl?.enableTorch(false)
            barcodeScanner.close()
            cameraExecutor.shutdown()
        }
    }

    if (cameraError != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = cameraError ?: "",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener(
                {
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val imageAnalyzer = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    processBarcodeFrame(
                                        imageProxy = imageProxy,
                                        scanner = barcodeScanner,
                                        hasEmitted = hasEmitted,
                                        lastEmitMs = lastEmitMs,
                                        isContinuous = latestContinuous,
                                        onDetected = { code -> latestOnDetected(code) }
                                    )
                                }
                            }
                        cameraProvider.unbindAll()
                        boundCamera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalyzer
                        )
                    } catch (e: Exception) {
                        cameraError = cameraUnavailableText
                    }
                },
                ContextCompat.getMainExecutor(ctx)
            )
            previewView
        }
    )
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processBarcodeFrame(
    imageProxy: ImageProxy,
    scanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    hasEmitted: AtomicBoolean,
    lastEmitMs: AtomicLong,
    isContinuous: Boolean,
    onDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null || (!isContinuous && hasEmitted.get())) {
        imageProxy.close()
        return
    }
    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    scanner.process(inputImage)
        .addOnSuccessListener { barcodes ->
            val code = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
            if (code != null) {
                if (isContinuous) {
                    val now = System.currentTimeMillis()
                    val prev = lastEmitMs.get()
                    if (now - prev >= 1200L && lastEmitMs.compareAndSet(prev, now)) {
                        onDetected(code)
                    }
                } else if (hasEmitted.compareAndSet(false, true)) {
                    onDetected(code)
                }
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
