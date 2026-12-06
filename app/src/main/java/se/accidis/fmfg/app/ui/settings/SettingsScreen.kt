package se.accidis.fmfg.app.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import se.accidis.fmfg.app.R
import se.accidis.fmfg.app.services.DocumentsRepository
import se.accidis.fmfg.app.services.Preferences
import se.accidis.fmfg.app.ui.components.FieldLabel
import se.accidis.fmfg.app.ui.theme.AppTheme

@Composable
fun SettingsScreen() {
    val appContext = LocalContext.current.applicationContext
    val viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    preferences = Preferences.getInstance(appContext),
                    documentsRepository = DocumentsRepository.getInstance(appContext)
                )
            }
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        onShowFbetChanged = viewModel::onShowFbetChanged,
        onShowAuthorChanged = viewModel::onShowAuthorChanged,
        onDefaultAuthorChanged = viewModel::onDefaultAuthorChanged
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onShowFbetChanged: (Boolean) -> Unit,
    onShowAuthorChanged: (Boolean) -> Unit,
    onDefaultAuthorChanged: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.preferences_nav_title)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSwitchItem(
                titleResId = R.string.preferences_show_fbet,
                descriptionResId = R.string.preferences_show_fbet_description,
                checked = uiState.showFbet,
                onCheckedChange = onShowFbetChanged
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            SettingsSwitchItem(
                titleResId = R.string.preferences_show_author,
                descriptionResId = R.string.preferences_show_author_description,
                checked = uiState.showAuthor,
                onCheckedChange = onShowAuthorChanged
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                TextField(
                    value = uiState.defaultAuthor,
                    onValueChange = onDefaultAuthorChanged,
                    label = { FieldLabel(R.string.preferences_default_author) },
                    supportingText = {
                        Text(stringResource(R.string.preferences_default_author_description))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    minLines = 3,
                    maxLines = 5
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    @StringRes titleResId: Int,
    @StringRes descriptionResId: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Switch
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(titleResId),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(descriptionResId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        SettingsContent(
            uiState = SettingsUiState(
                showFbet = true,
                showAuthor = true,
                defaultAuthor = "Kn Anna Andersson\nLogistikavdelningen\n070-123 45 67"
            ),
            onShowFbetChanged = {},
            onShowAuthorChanged = {},
            onDefaultAuthorChanged = {}
        )
    }
}
