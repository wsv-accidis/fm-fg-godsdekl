package se.accidis.fmfg.app.ui.documents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import se.accidis.fmfg.app.R
import se.accidis.fmfg.app.ui.components.FieldLabel
import se.accidis.fmfg.app.ui.components.KlassKodBottomSheet
import se.accidis.fmfg.app.ui.components.KlassKodChips
import se.accidis.fmfg.app.ui.components.rememberSheetDismissHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DocumentCustomRowBottomSheet(
    isEditing: Boolean,
    initialText: String,
    initialKlassKods: List<String>,
    onDelete: (() -> Unit)?,
    onDismiss: (text: String, klassKods: List<String>) -> Unit
) {
    var textFieldValue by rememberSaveable(
        initialText,
        stateSaver = TextFieldValue.Saver
    ) {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var selectedKlassKods by rememberSaveable(initialKlassKods) {
        mutableStateOf(initialKlassKods)
    }
    var isSuggestionsExpanded by remember { mutableStateOf(false) }
    var isKlassKodSheetVisible by rememberSaveable { mutableStateOf(false) }
    var isDeleteConfirmationVisible by rememberSaveable { mutableStateOf(false) }

    val textFocusRequester = remember { FocusRequester() }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val dismissWithAnimation = rememberSheetDismissHandler(sheetState)

    val notifyDismiss = {
        onDismiss(textFieldValue.text, selectedKlassKods)
    }

    LaunchedEffect(Unit) {
        textFocusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = notifyDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (isEditing) R.string.document_edit_custom_row else R.string.document_add_custom_row
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                if (isEditing && onDelete != null) {
                    IconButton(onClick = { isDeleteConfirmationVisible = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.material_remove)
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = isSuggestionsExpanded,
                onExpandedChange = { isSuggestionsExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                val suggestions = stringArrayResource(R.array.document_custom_row_text_suggestions)
                val filteredSuggestions = remember(suggestions, textFieldValue) {
                    val (tokenStart, tokenEnd) = findTokenBounds(
                        textFieldValue.text,
                        textFieldValue.selection.end
                    )
                    val token = textFieldValue.text.substring(tokenStart, tokenEnd)
                    suggestions.filter { it.contains(token, ignoreCase = true) }
                }

                TextField(
                    value = textFieldValue,
                    onValueChange = { newValue ->
                        val textChanged = newValue.text != textFieldValue.text
                        textFieldValue = newValue
                        if (textChanged) {
                            isSuggestionsExpanded = true
                        }
                    },
                    label = { FieldLabel(R.string.document_custom_row_text) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(textFocusRequester)
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    minLines = 2,
                    maxLines = 4
                )

                if (filteredSuggestions.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = isSuggestionsExpanded,
                        onDismissRequest = { isSuggestionsExpanded = false }
                    ) {
                        filteredSuggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion) },
                                onClick = {
                                    textFieldValue = applySuggestion(textFieldValue, suggestion)
                                    isSuggestionsExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            KlassKodChips(
                klassKodList = selectedKlassKods,
                onRemoveKlassKod = { kod -> selectedKlassKods = selectedKlassKods - kod },
                onAddClick = { isKlassKodSheetVisible = true },
                labelResId = R.string.document_custom_row_labels
            )

            Button(
                onClick = { dismissWithAnimation(notifyDismiss) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.generic_close))
            }
        }
    }

    if (isKlassKodSheetVisible) {
        KlassKodBottomSheet(
            selectedKlassKods = selectedKlassKods,
            onToggleKlassKod = { kod ->
                selectedKlassKods = if (selectedKlassKods.contains(kod)) {
                    selectedKlassKods - kod
                } else {
                    selectedKlassKods + kod
                }
            },
            onDismiss = { isKlassKodSheetVisible = false }
        )
    }

    if (isDeleteConfirmationVisible && onDelete != null) {
        AlertDialog(
            onDismissRequest = { isDeleteConfirmationVisible = false },
            text = {
                Text(stringResource(R.string.document_row_delete_heading))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isDeleteConfirmationVisible = false
                        dismissWithAnimation(onDelete)
                    }
                ) {
                    Text(stringResource(R.string.generic_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { isDeleteConfirmationVisible = false }) {
                    Text(stringResource(R.string.generic_no))
                }
            }
        )
    }
}

private fun findTokenBounds(text: String, cursor: Int): Pair<Int, Int> {
    val clampedCursor = cursor.coerceIn(0, text.length)
    var start = clampedCursor
    while (start > 0 && !text[start - 1].isWhitespace()) {
        start--
    }
    var end = clampedCursor
    while (end < text.length && !text[end].isWhitespace()) {
        end++
    }
    return start to end
}

private fun applySuggestion(current: TextFieldValue, suggestion: String): TextFieldValue {
    val (start, end) = findTokenBounds(current.text, current.selection.end)
    val before = current.text.substring(0, start)
    val after = current.text.substring(end)
    val needsTrailingSpace = after.isEmpty() || !after.first().isWhitespace()
    val inserted = if (needsTrailingSpace) "$suggestion " else suggestion
    val newText = before + inserted + after
    val newCursor = before.length + suggestion.length + 1
    return TextFieldValue(
        text = newText,
        selection = TextRange(newCursor.coerceAtMost(newText.length))
    )
}
