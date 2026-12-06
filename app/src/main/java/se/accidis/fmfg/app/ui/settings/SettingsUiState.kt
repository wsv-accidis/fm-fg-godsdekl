package se.accidis.fmfg.app.ui.settings

/**
 * UI state for the Settings screen.
 */
data class SettingsUiState(
    val showFbet: Boolean = false,
    val showAuthor: Boolean = false,
    val defaultAuthor: String = ""
)
