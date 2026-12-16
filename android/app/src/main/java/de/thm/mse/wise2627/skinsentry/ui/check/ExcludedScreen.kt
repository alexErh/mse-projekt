package de.thm.mse.wise2627.skinsentry.ui.check

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason

private val HorizontalPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)

private class ExcludedTexts(
    @StringRes val title: Int,
    @StringRes val reason: Int,
    @StringRes val advice: Int,
)

/** Texte je Ausschlussgrund; erschöpfend, damit ein neuer Grund nicht ohne Text bleibt. */
private fun ExclusionReason.texts(): ExcludedTexts = when (this) {
    ExclusionReason.UNDER_18 -> ExcludedTexts(
        R.string.excluded_under_18_title, R.string.excluded_under_18_reason, R.string.excluded_under_18_advice,
    )
    ExclusionReason.SKIN_TYPE_V_VI -> ExcludedTexts(
        R.string.excluded_skin_type_title, R.string.excluded_skin_type_reason, R.string.excluded_skin_type_advice,
    )
    ExclusionReason.MUCOSA -> ExcludedTexts(
        R.string.excluded_mucosa_title, R.string.excluded_mucosa_reason, R.string.excluded_mucosa_advice,
    )
    ExclusionReason.NAIL -> ExcludedTexts(
        R.string.excluded_nail_title, R.string.excluded_nail_reason, R.string.excluded_nail_advice,
    )
    ExclusionReason.OPEN_WOUND -> ExcludedTexts(
        R.string.excluded_open_wound_title, R.string.excluded_open_wound_reason, R.string.excluded_open_wound_advice,
    )
    ExclusionReason.COVERED -> ExcludedTexts(
        R.string.excluded_covered_title, R.string.excluded_covered_reason, R.string.excluded_covered_advice,
    )
}

/** Arztverweis bei einem Ausschlussgrund der Eignungsprüfung (ein Screen, nur die Texte wechseln). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcludedScreen(
    reason: ExclusionReason,
    onBack: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val texts = reason.texts()
    val colors = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.check_excluded_title),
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
            Button(
                onClick = onBackHome,
                shape = CardShape,
                modifier = Modifier
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(start = HorizontalPadding, end = HorizontalPadding, top = 8.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(text = stringResource(R.string.action_back_home), style = MaterialTheme.typography.labelLarge)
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
        ) {
            Text(
                text = stringResource(R.string.excluded_heading),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface, CardShape)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(texts.title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(texts.reason),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface,
                )
            }
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primaryContainer, CardShape)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.excluded_advice_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(texts.advice),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onPrimaryContainer,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.excluded_note),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
