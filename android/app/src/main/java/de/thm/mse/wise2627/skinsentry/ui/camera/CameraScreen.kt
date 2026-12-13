
package de.thm.mse.wise2627.skinsentry.ui.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.util.Log
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import java.io.File
import java.util.UUID
import de.thm.mse.wise2627.skinsentry.R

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
        }
    }

    var isCapturing by remember {
        mutableStateOf(false)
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

    Box(modifier = Modifier.fillMaxSize()) {

        if (permissionGranted) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .aspectRatio(0.95f)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                CameraPreview(
                    controller = cameraController,
                    modifier = Modifier.fillMaxSize(),
                )

                CameraGuideOverlay(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.65f)
                        .aspectRatio(1f),
                )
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
                    text = stringResource(R.string.camera_permission_title),
                )

                if (permissionDenied) {
                    Text(
                        text = stringResource(R.string.camera_permission_denied),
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
                            text = stringResource(R.string.camera_open_settings),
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

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        ) {
            Text(text = stringResource(R.string.action_back))
        }

        if (permissionGranted) {
            val captureDescription = stringResource(R.string.camera_capture)

            IconButton(
                enabled = !isCapturing,
                onClick = {
                    if (!isCapturing) {
                        isCapturing = true

                        val photoFile = File(
                            context.cacheDir,
                            "skinsentry_${UUID.randomUUID()}.jpg",
                        )

                        val outputOptions = ImageCapture.OutputFileOptions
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
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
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
            center = Offset(size.width / 2f, size.height / 2f),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

@Composable
private fun CameraPreview(
    controller: LifecycleCameraController,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraUnavailable by remember {
        mutableStateOf(false)
    }

    DisposableEffect(controller, lifecycleOwner) {
        try {
            controller.bindToLifecycle(lifecycleOwner)
        } catch (_: IllegalArgumentException) {
            cameraUnavailable = true
        } catch (_: IllegalStateException) {
            cameraUnavailable = true
        }

        onDispose {
            controller.unbind()
        }
    }

    if (cameraUnavailable) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.camera_unavailable))
        }
    } else {
        AndroidView(
            modifier = modifier,
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    this.controller = controller
                }
            },
        )
    }
}
