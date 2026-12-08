package de.thm.mse.wise2627.skinsentry.ui.check

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R

private val HorizontalPadding = 20.dp
private val OptionShape = RoundedCornerShape(12.dp)

/** Eine Auswahlzeile; [note] ist die optionale zweite Zeile. */
data class StepOption<T>(val value: T, val label: String, val note: String? = null)

/** Kopf der Schrittzeile: sichtbare Zeilen, ein Lesetext für TalkBack und Fortschritt (0..1). */
data class StepHeader(
    val line: String,
    val subLine: String? = null,
    val spokenLine: String = line,
    val progress: Float,
)

/** Inhalte der Hinweiskarte und des Fußtexts (nur Schritte 2a–2c). */
data class StepFooter(val infoCard: String, val footer: String)

/** Gemeinsame Schritt-Composable aller vier Schritte der Eignungsprüfung. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> EligibilityStepScreen(
    appBarTitle: String,
    header: StepHeader,
    question: String,
    explanation: String,
    options: List<StepOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    footer: StepFooter? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appBarTitle,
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
        bottomBar = {
            Button(
                onClick = onNext,
                enabled = selected != null,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(start = HorizontalPadding, end = HorizontalPadding, top = 8.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(text = stringResource(R.string.action_next), style = MaterialTheme.typography.labelLarge)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HorizontalPadding, vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier.clearAndSetSemantics {
                    text = AnnotatedString(header.spokenLine)
                },
            ) {
                Text(
                    text = header.line,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (header.subLine != null) {
                    Text(
                        text = header.subLine,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { header.progress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics { },
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = question,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.selectableGroup(),
            ) {
                options.forEach { option ->
                    OptionRow(
                        option = option,
                        isSelected = option.value == selected,
                        onClick = { onSelect(option.value) },
                    )
                }
            }
            if (footer != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = footer.infoCard,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer, OptionShape)
                        .padding(16.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = footer.footer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun <T> OptionRow(option: StepOption<T>, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(if (isSelected) colors.primaryContainer else colors.surface, OptionShape)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colors.primary else colors.outline,
                shape = OptionShape,
            )
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        RadioButton(selected = isSelected, onClick = null, modifier = Modifier.padding(8.dp))
        Spacer(Modifier.width(4.dp))
        Column {
            Text(
                text = option.label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
            )
            if (option.note != null) {
                Text(
                    text = option.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
