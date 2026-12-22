package de.thm.mse.wise2627.skinsentry.ui.result

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.data.quality.PhotoPreviewLoader
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.ui.check.label
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskHighContainer
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskHighContent
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskLowContainer
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskLowContent
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskMediumContainer
import de.thm.mse.wise2627.skinsentry.ui.theme.RiskMediumContent
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val HorizontalPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)
private val DateFormat =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.GERMANY)
private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.GERMANY)

private class RiskStyle(
    @StringRes val title: Int,
    @StringRes val text: Int,
    @StringRes val adviceTitle: Int,
    @StringRes val advice: Int,
    @DrawableRes val icon: Int,
    val container: Color,
    val content: Color,
)

/** Texte, Symbol und Farben je Stufe; erschöpfend, damit eine neue Stufe nicht ohne Text bleibt. */
private fun RiskLevel.style(): RiskStyle = when (this) {
    RiskLevel.LOW -> RiskStyle(
        R.string.result_low_title, R.string.result_low_text,
        R.string.result_low_advice_title, R.string.result_low_advice,
        R.drawable.ic_shield, RiskLowContainer, RiskLowContent,
    )
    RiskLevel.MEDIUM -> RiskStyle(
        R.string.result_medium_title, R.string.result_medium_text,
        R.string.result_medium_advice_title, R.string.result_medium_advice,
        R.drawable.ic_risk_medium, RiskMediumContainer, RiskMediumContent,
    )
    RiskLevel.HIGH -> RiskStyle(
        R.string.result_high_title, R.string.result_high_text,
        R.string.result_high_advice_title, R.string.result_high_advice,
        R.drawable.ic_risk_high, RiskHighContainer, RiskHighContent,
    )
}

/**
 * Ergebnis der Einstufung mit Empfehlung und Hinweis. Mit [riskLevel] bietet die Seite „Speichern“
 * und „Ohne Speichern beenden“, ohne Stufe nur „Fertig“ ([onPrimary]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    riskLevel: RiskLevel?,
    region: BodyRegion?,
    takenAt: Instant?,
    photoFile: File?,
    onBack: () -> Unit,
    onPrimary: () -> Unit,
    onFinishWithoutSaving: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.check_result_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surface,
                    titleContentColor = colors.onSurface,
                    navigationIconContentColor = colors.onSurface,
                ),
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(start = HorizontalPadding, end = HorizontalPadding, top = 8.dp, bottom = 16.dp),
            ) {
                Button(
                    onClick = onPrimary,
                    shape = CardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (riskLevel != null) R.string.action_save else R.string.action_done,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                if (riskLevel != null) {
                    TextButton(
                        onClick = onFinishWithoutSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.action_finish_without_saving),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HorizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ResultHeader(region = region, takenAt = takenAt, photoFile = photoFile)
            if (riskLevel != null) {
                val style = riskLevel.style()
                RiskCard(style)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface, CardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(style.adviceTitle),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(style.advice),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface, CardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.result_none_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.result_none_text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                    )
                }
            }
            Text(
                text = stringResource(R.string.result_disclaimer),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** Stufenkarte; Stufe und Kurztext werden als eine Einheit vorgelesen, die Farbe wiederholt nur. */
@Composable
private fun RiskCard(style: RiskStyle) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(style.container, CardShape)
            .padding(16.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(style.icon),
                contentDescription = null,
                tint = style.content,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(style.title),
                style = MaterialTheme.typography.headlineSmall,
                color = style.content,
                modifier = Modifier.semantics { heading() },
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(style.text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ResultHeader(region: BodyRegion?, takenAt: Instant?, photoFile: File?) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = photoFile) {
        value = withContext(Dispatchers.IO) { photoFile?.let { PhotoPreviewLoader.load(it) } }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = stringResource(R.string.result_photo_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(16.dp))
        }
        Column {
            if (region != null) {
                Text(
                    text = stringResource(region.label()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (takenAt != null) {
                val zoned = takenAt.atZone(ZoneId.systemDefault())
                Text(
                    text = stringResource(
                        R.string.result_taken_at,
                        DateFormat.format(zoned),
                        TimeFormat.format(zoned),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
