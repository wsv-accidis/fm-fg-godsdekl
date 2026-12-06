package se.accidis.fmfg.app.ui.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.accidis.fmfg.app.services.DocumentsRepository
import se.accidis.fmfg.app.services.Preferences

/**
 * ViewModel managing application preferences for the Settings screen.
 */
class SettingsViewModel(
    private val preferences: Preferences,
    private val documentsRepository: DocumentsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            showFbet = preferences.showFbetInDocument,
            showAuthor = preferences.showAuthorInDocument,
            defaultAuthor = preferences.defaultAuthor
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onShowFbetChanged(enabled: Boolean) {
        preferences.showFbetInDocument = enabled
        _uiState.update { it.copy(showFbet = enabled) }
    }

    fun onShowAuthorChanged(enabled: Boolean) {
        preferences.showAuthorInDocument = enabled
        _uiState.update { it.copy(showAuthor = enabled) }
    }

    fun onDefaultAuthorChanged(author: String) {
        val previousDefault = preferences.defaultAuthor.trim()
        preferences.defaultAuthor = author
        _uiState.update { it.copy(defaultAuthor = author) }
        documentsRepository.applyDefaultAuthorToEmptyDocument(
            previousDefault = previousDefault,
            newDefault = author.trim()
        )
    }
}
