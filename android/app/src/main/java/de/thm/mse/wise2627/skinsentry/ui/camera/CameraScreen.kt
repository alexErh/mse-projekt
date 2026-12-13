package de.thm.mse.wise2627.skinsentry.ui.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import de.thm.mse.wise2627.skinsentry.R
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoCaptured: (File) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            imageCaptureFlashMode = ImageCapture.FLASH_MODE_OFF
        }
    }

    var isCapturing by remember {
        mutableStateOf(false)
    }

    var cameraReady by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var canSwitchCamera by remember { mutableStateOf(false) }

    fun nextCameraSelector(): CameraSelector {
        return if (cameraController.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    fun updateCameraControls(ready: Boolean) {
        cameraReady = ready
        hasFlash = ready && cameraController.cameraInfo?.hasFlashUnit() == true
        canSwitchCamera = ready && runCatching {
            cameraController.hasCamera(nextCameraSelector())
        }.getOrDefault(false)
    }

    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
    }

    var permissionGranted by rememberSaveable {
        mutableStateOf(hasCameraPermission())
    }

    var permissionDenied by rememberSaveable {
        mutableStateOf(false)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
        permissionDenied = !granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionGranted = hasCameraPermission()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.check_camera_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_arrow_back,
                            ),
                            contentDescription = stringResource(
                                R.string.action_back,
                            ),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (permissionGranted) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.06f)
                            .clip(RoundedCornerShape(16.dp)),
                    ) {
                        CameraPreview(
                            controller = cameraController,
                            onCameraReady = { ready -> updateCameraControls(ready) },
                            modifier = Modifier.fillMaxSize(),
                        )

                        if (cameraReady) {
                            CameraGuideOverlay(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth(0.65f)
                                    .aspectRatio(1f),
                            )

                            Text(
                                text = stringResource(R.string.camera_capture_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            )

                            Text(
                                text = stringResource(R.string.camera_positioning_guide),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.camera_instruction),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val flashDescription = stringResource(
                            if (flashEnabled) R.string.camera_flash_off else R.string.camera_flash_on,
                        )
                        val flashButtonEnabled = cameraReady && hasFlash && !isCapturing

                        IconButton(
                            enabled = flashButtonEnabled,
                            onClick = {
                                try {
                                    val newFlashEnabled = !flashEnabled
                                    cameraController.imageCaptureFlashMode = if (newFlashEnabled) {
                                        ImageCapture.FLASH_MODE_ON
                                    } else {
                                        ImageCapture.FLASH_MODE_OFF
                                    }
                                    flashEnabled = newFlashEnabled
                                } catch (exception: Exception) {
                                    Log.e("SkinSentryCamera", "Blitz konnte nicht geändert werden", exception)
                                    Toast.makeText(context, R.string.camera_unavailable, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.semantics {
                                contentDescription = flashDescription
                            },
                        ) {
                            CameraFlashIcon(
                                flashEnabled = flashEnabled,
                                color = if (!flashButtonEnabled) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                } else if (flashEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }

                        val captureDescription = stringResource(R.string.camera_capture)

                        IconButton(
                            enabled = cameraReady && !isCapturing,
                            onClick = {
                                if (!isCapturing) {
                                    val captureStartedAt = SystemClock.elapsedRealtime()

                                    isCapturing = true

                                    val photoFile = File(
                                        context.cacheDir,
                                        "skinsentry_${UUID.randomUUID()}.jpg",
                                    )

                                    Log.i(
                                        "SkinSentryQualityTiming",
                                        "CAPTURE_START id=${photoFile.name} elapsedMs=$captureStartedAt",
                                    )

                                    val outputOptions =
                                        ImageCapture.OutputFileOptions
                                            .Builder(photoFile)
                                            .build()

                                    try {
                                        cameraController.takePicture(
                                            outputOptions,
                                            ContextCompat.getMainExecutor(context),
                                            object : ImageCapture.OnImageSavedCallback {

                                                override fun onImageSaved(
                                                    output: ImageCapture.OutputFileResults,
                                                ) {
                                                    isCapturing = false
                                                    val captureFinishedAt = SystemClock.elapsedRealtime()

                                                    Log.d(
                                                        "SkinSentryCamera",
                                                        "Foto gespeichert: ${photoFile.absolutePath}",
                                                    )

                                                    onPhotoCaptured(photoFile)
                                                }

                                                override fun onError(
                                                    exception: ImageCaptureException,
                                                ) {
                                                    isCapturing = false
                                                    photoFile.delete()

                                                    Log.e(
                                                        "SkinSentryCamera",
                                                        "Fotoaufnahme fehlgeschlagen",
                                                        exception,
                                                    )

                                                    Toast.makeText(
                                                        context,
                                                        R.string.camera_capture_error,
                                                        Toast.LENGTH_SHORT,
                                                    ).show()
                                                }
                                            },
                                        )
                                    } catch (exception: Exception) {
                                        isCapturing = false
                                        photoFile.delete()

                                        Log.e(
                                            "SkinSentryCamera",
                                            "Fotoaufnahme konnte nicht gestartet werden",
                                            exception,
                                        )

                                        Toast.makeText(
                                            context,
                                            R.string.camera_capture_error,
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(80.dp)
                                .semantics {
                                    contentDescription = captureDescription
                                },
                        ) {
                            val shutterColor = MaterialTheme.colorScheme.primary

                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .border(
                                        width = 3.dp,
                                        color = shutterColor,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .background(
                                            color = shutterColor,
                                            shape = CircleShape,
                                        ),
                                )
                            }
                        }

                        val switchDescription = stringResource(R.string.camera_switch)
                        val switchButtonEnabled = cameraReady && canSwitchCamera && !isCapturing

                        IconButton(
                            enabled = switchButtonEnabled,
                            onClick = {
                                try {
                                    val nextSelector = nextCameraSelector()
                                    if (cameraController.hasCamera(nextSelector)) {
                                        cameraController.imageCaptureFlashMode = ImageCapture.FLASH_MODE_OFF
                                        flashEnabled = false
                                        cameraController.cameraSelector = nextSelector
                                        updateCameraControls(cameraReady)
                                    }
                                } catch (exception: Exception) {
                                    Log.e("SkinSentryCamera", "Kamerawechsel fehlgeschlagen", exception)
                                    Toast.makeText(context, R.string.camera_unavailable, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.semantics {
                                contentDescription = switchDescription
                            },
                        ) {
                            CameraSwitchIcon(
                                color = if (switchButtonEnabled) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                },
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(
                            R.string.camera_permission_title,
                        ),
                    )

                    if (permissionDenied) {
                        Text(
                            text = stringResource(
                                R.string.camera_permission_denied,
                            ),
                        )

                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    "package:${context.packageName}".toUri(),
                                )
                                context.startActivity(intent)
                            },
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.camera_open_settings,
                                ),
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(
                                R.string.camera_permission_explanation,
                            ),
                        )

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.CAMERA,
                                )
                            },
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.camera_permission_request,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraGuideOverlay(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = Color.White,
            radius = size.minDimension / 2f - 3.dp.toPx(),
            center = Offset(
                size.width / 2f,
                size.height / 2f,
            ),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

@Composable
private fun CameraPreview(
    controller: LifecycleCameraController,
    onCameraReady: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCameraReady by rememberUpdatedState(onCameraReady)

    var cameraUnavailable by remember(controller) {
        mutableStateOf(false)
    }

    val previewView = remember(context, controller) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
            this.controller = controller
        }
    }

    DisposableEffect(controller, lifecycleOwner, previewView) {
        var active = true
        val streamObserver = Observer<PreviewView.StreamState> { state ->
            currentOnCameraReady(state == PreviewView.StreamState.STREAMING)
        }

        try {
            controller.bindToLifecycle(lifecycleOwner)
            previewView.previewStreamState.observe(lifecycleOwner, streamObserver)

            val initializationFuture = controller.initializationFuture
            initializationFuture.addListener({
                if (active) {
                    try {
                        initializationFuture.get()
                    } catch (exception: Exception) {
                        cameraUnavailable = true
                        currentOnCameraReady(false)
                        Log.e("SkinSentryCamera", "Kamera konnte nicht initialisiert werden", exception)
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (_: IllegalArgumentException) {
            cameraUnavailable = true
            currentOnCameraReady(false)
        } catch (_: IllegalStateException) {
            cameraUnavailable = true
            currentOnCameraReady(false)
        } catch (_: SecurityException) {
            cameraUnavailable = true
            currentOnCameraReady(false)
        }

        onDispose {
            active = false
            previewView.previewStreamState.removeObserver(streamObserver)
            controller.unbind()
            previewView.controller = null
            currentOnCameraReady(false)
        }
    }

    if (cameraUnavailable) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.camera_unavailable),
            )
        }
    } else {
        AndroidView(
            modifier = modifier,
            factory = { previewView },
        )
    }
}

@Composable
private fun CameraFlashIcon(
    flashEnabled: Boolean,
    color: Color,
) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val bolt = Path().apply {
            moveTo(size.width * 0.57f, size.height * 0.08f)
            lineTo(size.width * 0.20f, size.height * 0.55f)
            lineTo(size.width * 0.47f, size.height * 0.55f)
            lineTo(size.width * 0.40f, size.height * 0.92f)
            lineTo(size.width * 0.80f, size.height * 0.40f)
            lineTo(size.width * 0.53f, size.height * 0.40f)
            close()
        }
        drawPath(path = bolt, color = color, style = Stroke(width = 1.7.dp.toPx()))
        if (!flashEnabled) {
            drawLine(
                color = color,
                start = Offset(size.width * 0.12f, size.height * 0.12f),
                end = Offset(size.width * 0.88f, size.height * 0.88f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun CameraSwitchIcon(color: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = 1.8.dp.toPx()
        fun arrow(from: Offset, to: Offset, upper: Offset, lower: Offset) {
            drawLine(color, from, to, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, upper, to, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, lower, to, strokeWidth = stroke, cap = StrokeCap.Round)
        }
        arrow(
            Offset(size.width * 0.15f, size.height * 0.33f),
            Offset(size.width * 0.85f, size.height * 0.33f),
            Offset(size.width * 0.64f, size.height * 0.13f),
            Offset(size.width * 0.64f, size.height * 0.53f),
        )
        arrow(
            Offset(size.width * 0.85f, size.height * 0.67f),
            Offset(size.width * 0.15f, size.height * 0.67f),
            Offset(size.width * 0.36f, size.height * 0.47f),
            Offset(size.width * 0.36f, size.height * 0.87f),
        )
    }
}
