package de.thm.mse.wise2627.skinsentry.ui.spots

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import de.thm.mse.wise2627.skinsentry.ui.check.label
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(12.dp)

// Die Oberfläche ist nur deutsch, deshalb unabhängig von der Gerätesprache.
private val DateFormat =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.GERMANY)

/** Gespeicherte Hautstellen, neueste zuerst. Verlauf und Löschen folgen in M3. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinSpotsScreen(
    uiState: SkinSpotsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.skin_spots_title),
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
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val direction = LocalLayoutDirection.current
        LazyColumn(
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(direction) + ScreenPadding,
                top = innerPadding.calculateTopPadding() + ScreenPadding,
                end = innerPadding.calculateEndPadding(direction) + ScreenPadding,
                bottom = innerPadding.calculateBottomPadding() + ScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (!uiState.isLoading && uiState.spots.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.skin_spots_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(uiState.spots, key = { it.id }) { SpotCard(it) }
        }
    }
}

/** Überschrift ist der Name; ohne Namen rückt die Körperregion an seine Stelle. */
@Composable
private fun SpotCard(spot: SkinSpot) {
    val colors = MaterialTheme.colorScheme
    val region = stringResource(spot.region.label())
    val date = DateFormat.format(spot.createdAt.atZone(ZoneId.systemDefault()))
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, CardShape)
            .border(1.dp, colors.outlineVariant, CardShape)
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
    ) {
        Text(
            text = spot.name ?: region,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
        if (spot.name != null) {
            Text(
                text = region,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(R.string.skin_spots_created, date),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Preview(name = "Hautstellen", showSystemUi = true)
@Composable
private fun SkinSpotsScreenPreview() {
    val now = Instant.parse("2026-12-16T12:00:00Z")
    SkinSentryTheme {
        SkinSpotsScreen(
            uiState = SkinSpotsUiState(
                isLoading = false,
                spots = listOf(
                    SkinSpot(2, "Leberfleck am Gürtel", BodyRegion.ABDOMEN, now),
                    SkinSpot(1, null, BodyRegion.LEFT_UPPER_ARM, now),
                ),
            ),
            onBack = {},
        )
    }
}

@Preview(name = "Hautstellen leer", showSystemUi = true)
@Composable
private fun SkinSpotsScreenEmptyPreview() {
    SkinSentryTheme { SkinSpotsScreen(uiState = SkinSpotsUiState(isLoading = false), onBack = {}) }
}
