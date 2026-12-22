package de.thm.mse.wise2627.skinsentry.ui.save

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.ui.check.label
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme

private const val MAX_NAME_LENGTH = 40

/**
 * Bestätigung vor dem Speichern: Körperregion, vorausgewählt mit [initialRegion], und optionaler
 * Name. Während des Speicherns lässt sich der Dialog weder ändern noch schließen.
 */
@Composable
fun SaveSpotDialog(
    initialRegion: BodyRegion,
    state: SaveSpotUiState,
    onSave: (region: BodyRegion, name: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var region by rememberSaveable { mutableStateOf(initialRegion) }
    var name by rememberSaveable { mutableStateOf("") }
    val isSaving = state == SaveSpotUiState.SAVING

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        modifier = modifier,
        title = { Text(text = stringResource(R.string.save_spot_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                RegionField(selected = region, enabled = !isSaving, onSelect = { region = it })
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                    enabled = !isSaving,
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.save_spot_name)) },
                    supportingText = { Text(text = stringResource(R.string.save_spot_name_hint)) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state == SaveSpotUiState.FAILED) {
                    Text(
                        text = stringResource(R.string.save_spot_error),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !isSaving, onClick = { onSave(region, name) }) {
                Text(
                    text = stringResource(
                        if (isSaving) R.string.save_spot_saving else R.string.action_save,
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegionField(selected: BodyRegion, enabled: Boolean, onSelect: (BodyRegion) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it && enabled },
    ) {
        OutlinedTextField(
            value = stringResource(selected.label()),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            label = { Text(text = stringResource(R.string.save_spot_region)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            BodyRegion.entries.forEach { region ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(region.label())) },
                    onClick = {
                        onSelect(region)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(name = "Speichern")
@Composable
private fun SaveSpotDialogPreview() {
    SkinSentryTheme {
        SaveSpotDialog(
            initialRegion = BodyRegion.LEFT_UPPER_ARM,
            state = SaveSpotUiState.EDITING,
            onSave = { _, _ -> },
            onDismiss = {},
        )
    }
}

@Preview(name = "Speichern fehlgeschlagen", fontScale = 1.3f)
@Composable
private fun SaveSpotDialogFailedPreview() {
    SkinSentryTheme {
        SaveSpotDialog(
            initialRegion = BodyRegion.LEFT_UPPER_ARM,
            state = SaveSpotUiState.FAILED,
            onSave = { _, _ -> },
            onDismiss = {},
        )
    }
}
