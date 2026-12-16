package de.thm.mse.wise2627.skinsentry.ui.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme

private val HorizontalPadding = 20.dp
private val VerticalPadding = 24.dp

/**
 * Startseite (M1): statisch, ohne Laden/Fehler. [onStartCheck] startet den Prüfablauf,
 * [onOpenSkinSpots] öffnet die gespeicherten Hautstellen (Navigation in AppNavHost).
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onStartCheck: () -> Unit = {},
    onOpenSkinSpots: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = { HomeTopBar() },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Mindesthöhe = sichtbare Höhe: Button sitzt unten; bei großer Schrift
            // wächst die Spalte und der Button rutscht scrollbar unter den Text.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = HorizontalPadding, vertical = VerticalPadding),
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(
                    Modifier
                        .weight(1f)
                        .heightIn(min = VerticalPadding),
                )
                StartCheckButton(onClick = onStartCheck)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenSkinSpots,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_skin_spots),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_shield),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

@Composable
private fun StartCheckButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_scan),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.home_start_check),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(name = "Startseite", showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    SkinSentryTheme { HomeScreen() }
}

@Preview(name = "Startseite 130 %", showSystemUi = true, fontScale = 1.3f)
@Composable
private fun HomeScreenLargeFontPreview() {
    SkinSentryTheme { HomeScreen() }
}
