package com.retiera.camera.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.retiera.camera.core.MediaStoreSaver
import com.retiera.camera.core.ReferenceStore
import com.retiera.camera.core.SobelEdgeDetector
import com.retiera.camera.core.TiltSensorMonitor
import com.retiera.camera.ui.strings.AppLanguage
import com.retiera.camera.ui.strings.AppStrings
import com.retiera.camera.ui.theme.RetieraMatchGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CameraScreen(
    strings: AppStrings,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val refStore = remember { ReferenceStore(context) }

    var aspectRatio by remember { mutableStateOf(AspectRatioPreset.RATIO_4_5) }
    var overlayMode by remember { mutableStateOf(OverlayMode.EDGE) }
    var overlayOpacity by remember { mutableFloatStateOf(0.45f) }
    var edgeColor by remember { mutableStateOf(EdgeColorOption.WHITE) }
    var showGrid by remember { mutableStateOf(true) }
    var flashEnabled by remember { mutableStateOf(false) }
    var timerEnabled by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableIntStateOf(0) }
    var isAeAfLocked by remember { mutableStateOf(false) }
    var showExposureSlider by remember { mutableStateOf(false) }

    var exposureRange by remember { mutableStateOf(-2..2) }
    var exposureIndex by remember { mutableIntStateOf(0) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(4f) }

    var refBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var edgeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var profiles by remember { mutableStateOf(refStore.loadAll()) }
    var activeProfile by remember { mutableStateOf<ReferenceProfile?>(null) }
    var liveTilt by remember { mutableStateOf(TiltReading()) }
    var refTilt by remember { mutableStateOf<TiltReading?>(null) }

    var showProfilesSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    var camera by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
    val previewView = remember { PreviewView(context) }

    DisposableEffect(context) {
        val monitor = TiltSensorMonitor(context) { reading ->
            liveTilt = reading
        }
        monitor.start()
        onDispose { monitor.stop() }
    }

    LaunchedEffect(refBitmap) {
        val current = refBitmap
        edgeBitmap = if (current != null) {
            SobelEdgeDetector.generateEdgeBitmap(current)
        } else {
            null
        }
    }

    LaunchedEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.unbindAll()
                val bound = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
                camera = bound
                val evState = bound.cameraInfo.exposureState
                if (evState.isExposureCompensationSupported) {
                    val range = evState.exposureCompensationRange
                    if (range.lower < range.upper) {
                        exposureRange = range.lower..range.upper
                        exposureIndex = evState.exposureCompensationIndex.coerceIn(range.lower, range.upper)
                    }
                }
                val zState = bound.cameraInfo.zoomState.value
                if (zState != null && zState.minZoomRatio < zState.maxZoomRatio) {
                    minZoom = zState.minZoomRatio
                    maxZoom = zState.maxZoomRatio.coerceAtMost(8f)
                    zoomRatio = zState.zoomRatio.coerceIn(minZoom, maxZoom)
                }
            } catch (_: Throwable) {
                Toast.makeText(context, strings.cameraInitFailed, Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(flashEnabled) {
        imageCapture.flashMode = if (flashEnabled) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = SobelEdgeDetector.decodeSampledFromUri(context, uri)
                if (decoded != null) {
                    refBitmap = decoded
                    activeProfile = null
                    refTilt = liveTilt
                } else {
                    Toast.makeText(context, strings.referenceLoadFailed, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun captureCleanPhoto() {
        val label = activeProfile?.name ?: "Shot"
        val pendingUri = MediaStoreSaver.createPendingImageUri(context, label)
        if (pendingUri == null) {
            Toast.makeText(context, strings.photoSaveFailed, Toast.LENGTH_SHORT).show()
            return
        }
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            pendingUri,
            android.content.ContentValues()
        ).build()

        runCatching {
            imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        MediaStoreSaver.markSaved(context, pendingUri)
                        Toast.makeText(context, strings.photoSaved, Toast.LENGTH_SHORT).show()
                    }

                    override fun onError(exception: ImageCaptureException) {
                        MediaStoreSaver.discardPending(context, pendingUri)
                        Toast.makeText(context, strings.photoSaveFailed, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }.onFailure {
            MediaStoreSaver.discardPending(context, pendingUri)
            Toast.makeText(context, strings.photoSaveFailed, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F16))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Utility Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { flashEnabled = !flashEnabled }) {
                    Icon(
                        imageVector = if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = null,
                        tint = if (flashEnabled) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
                IconButton(onClick = { timerEnabled = !timerEnabled }) {
                    Icon(
                        imageVector = if (timerEnabled) Icons.Rounded.Timer else Icons.Rounded.TimerOff,
                        contentDescription = null,
                        tint = if (timerEnabled) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
                IconButton(onClick = { showGrid = !showGrid }) {
                    Icon(
                        imageVector = Icons.Rounded.GridOn,
                        contentDescription = null,
                        tint = if (showGrid) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
                IconButton(onClick = { showExposureSlider = !showExposureSlider }) {
                    Icon(
                        imageVector = Icons.Rounded.Exposure,
                        contentDescription = null,
                        tint = if (showExposureSlider) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showProfilesSheet = true }) {
                    Icon(Icons.Rounded.Folder, contentDescription = strings.profilesTitle, tint = Color.White)
                }
                IconButton(onClick = { showSettingsSheet = true }) {
                    Icon(Icons.Rounded.Settings, contentDescription = strings.settingsTitle, tint = Color.White)
                }
            }
        }

        // Aspect Ratio Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            AspectRatioPreset.entries.forEach { preset ->
                FilterChip(
                    selected = aspectRatio == preset,
                    onClick = { aspectRatio = preset },
                    label = { Text(preset.label, fontSize = 12.sp) }
                )
            }
        }

        // Viewfinder + Overlay (strictly visual only)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio.ratio)
                    .clip(RoundedCornerShape(14.dp))
                    .pointerInput(camera) {
                        detectTransformGestures { _, _, zoomChange, _ ->
                            val activeCam = camera ?: return@detectTransformGestures
                            if (minZoom < maxZoom) {
                                val next = (zoomRatio * zoomChange).coerceIn(minZoom, maxZoom)
                                zoomRatio = next
                                runCatching { activeCam.cameraControl.setZoomRatio(next) }
                            }
                        }
                    }
                    .pointerInput(camera, isAeAfLocked) {
                        detectTapGestures { offset ->
                            val activeCam = camera ?: return@detectTapGestures
                            runCatching {
                                val point = previewView.meteringPointFactory.createPoint(offset.x, offset.y)
                                val flags = FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                val builder = FocusMeteringAction.Builder(point, flags)
                                if (isAeAfLocked) {
                                    builder.disableAutoCancel()
                                } else {
                                    builder.setAutoCancelDuration(3, TimeUnit.SECONDS)
                                }
                                activeCam.cameraControl.startFocusAndMetering(builder.build())
                            }
                        }
                    }
            ) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )

                // Visual-only Reference Overlay
                val clampedAlpha = overlayOpacity.coerceIn(0.1f, 0.7f)
                when (overlayMode) {
                    OverlayMode.GHOST -> {
                        refBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = clampedAlpha,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    OverlayMode.EDGE -> {
                        edgeBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = clampedAlpha,
                                colorFilter = ColorFilter.tint(edgeColor.color),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Rule of thirds grid
                if (showGrid) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 1.dp.toPx()
                        val lineColor = Color.White.copy(alpha = 0.28f)
                        drawLine(lineColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), stroke)
                        drawLine(lineColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), stroke)
                        drawLine(lineColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), stroke)
                        drawLine(lineColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), stroke)
                    }
                }

                // Subtle Live Tilt Match Pill
                refTilt?.let { target ->
                    val dPitch = liveTilt.pitchDeg - target.pitchDeg
                    val dRoll = liveTilt.rollDeg - target.rollDeg
                    val matched = abs(dPitch) <= 2.5f && abs(dRoll) <= 2.5f
                    Surface(
                        color = if (matched) RetieraMatchGreen.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                    ) {
                        Text(
                            text = if (matched) {
                                strings.tiltMatched
                            } else {
                                "ΔP ${dPitch.roundToInt()}° · ΔR ${dRoll.roundToInt()}°"
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // Countdown Overlay
                if (countdownSeconds > 0) {
                    Text(
                        text = countdownSeconds.toString(),
                        color = Color.White,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // Optional Exposure Slider
        if (showExposureSlider && exposureRange.first < exposureRange.last) {
            val minEv = exposureRange.first.toFloat()
            val maxEv = exposureRange.last.toFloat()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.exposureLabel, color = Color.White, fontSize = 12.sp)
                Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                Slider(
                    value = exposureIndex.toFloat().coerceIn(minEv, maxEv),
                    onValueChange = { raw ->
                        val next = raw.roundToInt().coerceIn(exposureRange.first, exposureRange.last)
                        exposureIndex = next
                        runCatching { camera?.cameraControl?.setExposureCompensationIndex(next) }
                    },
                    valueRange = minEv..maxEv,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Overlay Controls when a reference is loaded
        if (refBitmap != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = overlayMode == OverlayMode.EDGE,
                            onClick = { overlayMode = OverlayMode.EDGE },
                            label = { Text(strings.overlayEdge, fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = overlayMode == OverlayMode.GHOST,
                            onClick = { overlayMode = OverlayMode.GHOST },
                            label = { Text(strings.overlayGhost, fontSize = 12.sp) }
                        )
                    }

                    if (overlayMode == OverlayMode.EDGE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EdgeColorOption.entries.forEach { opt ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(opt.color)
                                        .border(
                                            width = if (edgeColor == opt) 2.5.dp else 1.dp,
                                            color = if (edgeColor == opt) MaterialTheme.colorScheme.primary else Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable { edgeColor = opt }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            refBitmap = null
                            edgeBitmap = null
                            activeProfile = null
                            refTilt = null
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.clearReference, tint = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.opacityLabel} ${(overlayOpacity * 100).roundToInt()}%",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                    Slider(
                        value = overlayOpacity.coerceIn(0.1f, 0.7f),
                        onValueChange = { overlayOpacity = it.coerceIn(0.1f, 0.7f) },
                        valueRange = 0.1f..0.7f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bottom Shutter & Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = strings.pickReference,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Shutter button
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color.White, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable {
                        if (countdownSeconds > 0) return@clickable
                        if (timerEnabled) {
                            scope.launch {
                                for (s in 3 downTo 1) {
                                    countdownSeconds = s
                                    delay(1000L)
                                }
                                countdownSeconds = 0
                                captureCleanPhoto()
                            }
                        } else {
                            captureCleanPhoto()
                        }
                    }
            )

            // AE/AF Lock toggle
            IconButton(onClick = { isAeAfLocked = !isAeAfLocked }) {
                Icon(
                    imageVector = if (isAeAfLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = if (isAeAfLocked) strings.aeAfLocked else strings.aeAfUnlocked,
                    tint = if (isAeAfLocked) MaterialTheme.colorScheme.primary else Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }

    if (showProfilesSheet) {
        ProfilesSheet(
            strings = strings,
            profiles = profiles,
            canSaveCurrent = refBitmap != null,
            activeProfileId = activeProfile?.id,
            onSaveCurrent = { name ->
                val bmp = refBitmap ?: return@ProfilesSheet
                val saved = refStore.saveProfile(name, bmp, liveTilt.pitchDeg, liveTilt.rollDeg)
                if (saved != null) {
                    profiles = refStore.loadAll()
                    activeProfile = saved
                    refTilt = TiltReading(saved.pitchDeg, saved.rollDeg)
                    Toast.makeText(context, strings.profileSaved, Toast.LENGTH_SHORT).show()
                }
            },
            onSelectProfile = { profile ->
                scope.launch {
                    val bmp = SobelEdgeDetector.decodeSampledFromFile(profile.imagePath)
                    if (bmp != null) {
                        refBitmap = bmp
                        activeProfile = profile
                        refTilt = TiltReading(profile.pitchDeg, profile.rollDeg)
                        showProfilesSheet = false
                    } else {
                        Toast.makeText(context, strings.referenceLoadFailed, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDeleteProfile = { profile ->
                profiles = refStore.deleteProfile(profile.id)
                if (activeProfile?.id == profile.id) {
                    activeProfile = null
                }
            },
            onDismiss = { showProfilesSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            strings = strings,
            language = language,
            onLanguageChange = onLanguageChange,
            onDismiss = { showSettingsSheet = false }
        )
    }
}
