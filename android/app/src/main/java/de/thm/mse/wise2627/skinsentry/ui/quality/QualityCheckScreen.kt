package de.thm.mse.wise2627.skinsentry.ui.quality

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.data.quality.PhotoPreviewLoader
import de.thm.mse.wise2627.skinsentry.domain.quality.ImageQualityResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Prüfseite: erst Schärfe und Belichtung, dann die Einstufung. [assessment] liefert der Aufrufer,
 * der sie nach bestandener Qualitätsprüfung startet und zum Ergebnis wechselt. [onRetry] führt
 * zurück zur Kamera, [onRetryAssessment] wiederholt nur die Einstufung desselben Fotos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QualityCheckScreen(
    photoFile: File?,
    onRetry: () -> Unit,
    assessment: RiskAssessmentUiState,
    onRetryAssessment: () -> Unit,
    qualityViewModel: QualityCheckViewModel = viewModel(),
) {
    val uiState by qualityViewModel.uiState.collectAsState()

    LaunchedEffect(photoFile, qualityViewModel) {
        qualityViewModel.checkPhoto(photoFile)
    }

    LaunchedEffect(photoFile, uiState) {
        val result = when (val state = uiState) {
            QualityCheckUiState.Loading -> null
            is QualityCheckUiState.Checked -> state.result.name
            QualityCheckUiState.Error -> "ERROR"
        }

        if (photoFile != null && result != null) {
            withFrameNanos { }
            withFrameNanos { }

            val resultDisplayedAt = SystemClock.elapsedRealtime()

            Log.i(
                "SkinSentryQualityTiming",
                "QUALITY_RESULT id=${photoFile.name} " +
                        "elapsedMs=$resultDisplayedAt result=$result",
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.screening_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onRetry) {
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
                    navigationIconContentColor =
                        MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Die gemeinsame Fortschrittsanzeige kann hier ergänzt werden.

            ScreeningPhotoPreview(
                photoFile = photoFile,
                uiState = uiState,
            )

            Text(
                text = stringResource(R.string.screening_headline),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )

            Text(
                text = stringResource(R.string.screening_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            ScreeningStepsCard(
                uiState = uiState,
                assessment = assessment,
                onRetry = onRetry,
                onRetryAssessment = onRetryAssessment,
            )

            Text(
                text = stringResource(R.string.screening_privacy),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(R.string.screening_disclaimer),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Zeigt das aufgenommene Foto mit einem Statusindikator.
 */
@Composable
private fun ScreeningPhotoPreview(
    photoFile: File?,
    uiState: QualityCheckUiState,
) {
    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = photoFile,
    ) {
        value = null

        value = withContext(Dispatchers.IO) {
            photoFile?.let { PhotoPreviewLoader.load(it) }
        }
    }

    val isLoading = uiState == QualityCheckUiState.Loading

    val isAccepted =
        (uiState as? QualityCheckUiState.Checked)?.result ==
                ImageQualityResult.OK

    val indicatorColor = when {
        isLoading || isAccepted ->
            MaterialTheme.colorScheme.primary

        else ->
            MaterialTheme.colorScheme.error
    }

    Box(
        modifier = Modifier.size(156.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                ),
            contentAlignment = Alignment.Center,
        ) {
            bitmap?.let { photo ->
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                color = indicatorColor,
                strokeWidth = 4.dp,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 4.dp,
                        color = indicatorColor,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

/**
 * Gemeinsame Darstellung der drei Screening-Schritte.
 */
@Composable
private fun ScreeningStepsCard(
    uiState: QualityCheckUiState,
    assessment: RiskAssessmentUiState,
    onRetry: () -> Unit,
    onRetryAssessment: () -> Unit,
) {
    val assessed = assessment is RiskAssessmentUiState.Assessed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Schritt 1: Qualitätsprüfung (#20)
            when (val state = uiState) {
                QualityCheckUiState.Loading -> {
                    ScreeningStep(
                        title = stringResource(
                            R.string.screening_quality_pending,
                        ),
                        status = ScreeningStepStatus.LOADING,
                    )
                }

                is QualityCheckUiState.Checked -> {
                    if (state.result == ImageQualityResult.OK) {
                        ScreeningStep(
                            title = stringResource(
                                R.string.screening_quality_checked,
                            ),
                            status = ScreeningStepStatus.COMPLETED,
                        )
                    } else {
                        RejectedPhotoStep(
                            result = state.result,
                            onRetry = onRetry,
                        )
                    }
                }

                QualityCheckUiState.Error -> {
                    ScreeningStep(
                        title = stringResource(
                            R.string.quality_check_error_title,
                        ),
                        description = stringResource(
                            R.string.quality_check_error_description,
                        ),
                        status = ScreeningStepStatus.FAILED,
                        onRetry = onRetry,
                    )
                }
            }

            // Schritt 2: KI-Klassifikation (#24); ein Fehler zeigt nie eine Stufe.
            if (assessment == RiskAssessmentUiState.Failed) {
                ScreeningStep(
                    title = stringResource(R.string.screening_features_failed_title),
                    description = stringResource(R.string.screening_features_failed_description),
                    status = ScreeningStepStatus.FAILED,
                    onRetry = onRetryAssessment,
                )
            } else {
                ScreeningStep(
                    title = stringResource(R.string.screening_features),
                    status = when {
                        assessment == RiskAssessmentUiState.Running -> ScreeningStepStatus.LOADING
                        assessed -> ScreeningStepStatus.COMPLETED
                        else -> ScreeningStepStatus.PENDING
                    },
                )
            }

            // Schritt 3: Handlungsempfehlung; mit der Stufe steht sie fest.
            ScreeningStep(
                title = stringResource(R.string.screening_guidance),
                status = if (assessed) ScreeningStepStatus.COMPLETED else ScreeningStepStatus.PENDING,
            )
        }
    }
}

@Composable
private fun RejectedPhotoStep(
    result: ImageQualityResult,
    onRetry: () -> Unit,
) {
    val (titleRes, descriptionRes) = when (result) {
        ImageQualityResult.BLURRY ->
            R.string.quality_check_blurry_title to
                    R.string.quality_check_blurry_description

        ImageQualityResult.TOO_DARK ->
            R.string.quality_check_dark_title to
                    R.string.quality_check_dark_description

        ImageQualityResult.TOO_BRIGHT ->
            R.string.quality_check_bright_title to
                    R.string.quality_check_bright_description

        ImageQualityResult.OK -> return
    }

    ScreeningStep(
        title = stringResource(titleRes),
        description = stringResource(descriptionRes),
        status = ScreeningStepStatus.FAILED,
        onRetry = onRetry,
    )
}

private enum class ScreeningStepStatus {
    PENDING,
    LOADING,
    COMPLETED,
    FAILED,
}

/**
 * Einzelner Screening-Schritt mit Status und optionaler Wiederholung.
 */
@Composable
private fun ScreeningStep(
    title: String,
    status: ScreeningStepStatus,
    description: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val titleColor = when (status) {
        ScreeningStepStatus.FAILED ->
            MaterialTheme.colorScheme.error

        ScreeningStepStatus.PENDING ->
            MaterialTheme.colorScheme.onSurfaceVariant

        else ->
            MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ScreeningStatusIcon(
            status = status,
            modifier = Modifier.padding(top = 3.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = titleColor,
            )

            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (onRetry != null) {
            TextButton(
                onClick = onRetry,
            ) {
                Text(
                    text = stringResource(R.string.quality_check_retry),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun ScreeningStatusIcon(
    status: ScreeningStepStatus,
    modifier: Modifier = Modifier,
) {
    val color = when (status) {
        ScreeningStepStatus.PENDING ->
            MaterialTheme.colorScheme.outlineVariant

        ScreeningStepStatus.FAILED ->
            MaterialTheme.colorScheme.error

        else ->
            MaterialTheme.colorScheme.primary
    }

    if (status == ScreeningStepStatus.LOADING) {
        CircularProgressIndicator(
            modifier = modifier.size(20.dp),
            color = color,
            strokeWidth = 2.dp,
        )
    } else {
        Canvas(
            modifier = modifier.size(20.dp),
        ) {
            val strokeWidth = 1.5.dp.toPx()

            drawCircle(
                color = color,
                radius = size.minDimension / 2f - strokeWidth,
                style = Stroke(width = strokeWidth),
            )

            when (status) {
                ScreeningStepStatus.COMPLETED -> {
                    drawLine(
                        color = color,
                        start = Offset(
                            size.width * 0.25f,
                            size.height * 0.50f,
                        ),
                        end = Offset(
                            size.width * 0.43f,
                            size.height * 0.68f,
                        ),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )

                    drawLine(
                        color = color,
                        start = Offset(
                            size.width * 0.43f,
                            size.height * 0.68f,
                        ),
                        end = Offset(
                            size.width * 0.75f,
                            size.height * 0.32f,
                        ),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }

                ScreeningStepStatus.FAILED -> {
                    drawLine(
                        color = color,
                        start = Offset(
                            size.width * 0.32f,
                            size.height * 0.32f,
                        ),
                        end = Offset(
                            size.width * 0.68f,
                            size.height * 0.68f,
                        ),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )

                    drawLine(
                        color = color,
                        start = Offset(
                            size.width * 0.68f,
                            size.height * 0.32f,
                        ),
                        end = Offset(
                            size.width * 0.32f,
                            size.height * 0.68f,
                        ),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }

                else -> Unit
            }
        }
    }
}
