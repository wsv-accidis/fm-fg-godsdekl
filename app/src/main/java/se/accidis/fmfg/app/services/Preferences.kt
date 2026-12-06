package se.accidis.fmfg.app.services

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.UUID

/**
 * Wrapper for Android shared preferences. Used to store application data between launches.
 */
class Preferences private constructor(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    var currentDocumentId: UUID?
        get() = prefs.getString(Keys.CURRENT_DOCUMENT_ID, null)?.let {
            try {
                UUID.fromString(it)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        set(value) {
            prefs.edit {
                if (value != null) {
                    putString(Keys.CURRENT_DOCUMENT_ID, value.toString())
                } else {
                    remove(Keys.CURRENT_DOCUMENT_ID)
                }
            }
        }

    var defaultAuthor: String
        get() = prefs.getString(Keys.DEFAULT_AUTHOR, "").orEmpty()
        set(value) {
            prefs.edit {
                putString(Keys.DEFAULT_AUTHOR, value)
            }
        }

    var showAuthorInDocument: Boolean
        get() = prefs.getBoolean(Keys.SHOW_AUTHOR_IN_DOCUMENT, false)
        set(value) {
            prefs.edit {
                putBoolean(Keys.SHOW_AUTHOR_IN_DOCUMENT, value)
            }
        }

    var showFbetInDocument: Boolean
        get() = prefs.getBoolean(Keys.SHOW_FBET_IN_DOCUMENT, false)
        set(value) {
            prefs.edit {
                putBoolean(Keys.SHOW_FBET_IN_DOCUMENT, value)
            }
        }

    fun shouldShowAuthorInDocument(): Boolean = showAuthorInDocument

    fun shouldShowFbetInDocument(): Boolean = showFbetInDocument

    val showAuthorInDocumentFlow: Flow<Boolean> =
        booleanPreferenceFlow(Keys.SHOW_AUTHOR_IN_DOCUMENT) { showAuthorInDocument }

    val showFbetInDocumentFlow: Flow<Boolean> =
        booleanPreferenceFlow(Keys.SHOW_FBET_IN_DOCUMENT) { showFbetInDocument }

    private fun booleanPreferenceFlow(key: String, getter: () -> Boolean): Flow<Boolean> =
        callbackFlow {
            trySend(getter())
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
                if (changedKey == key || changedKey == null) {
                    trySend(getter())
                }
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            awaitClose {
                prefs.unregisterOnSharedPreferenceChangeListener(listener)
            }
        }.distinctUntilChanged()

    /**
     * Preference keys used in shared preferences storage.
     */
    object Keys {
        const val CURRENT_DOCUMENT_ID: String = "CurrentDocumentId"
        const val DEFAULT_AUTHOR: String = "DefaultAuthor"
        const val SHOW_AUTHOR_IN_DOCUMENT: String = "ShowAuthorInDocument"
        const val SHOW_FBET_IN_DOCUMENT: String = "ShowFbetInDocument"
    }

    companion object {
        const val PREFERENCES_FILE: String = "ThePreferences"

        @Volatile
        private var singleton: Preferences? = null

        @JvmStatic
        fun getInstance(context: Context): Preferences =
            singleton ?: synchronized(this) {
                singleton ?: Preferences(context).also { singleton = it }
            }
    }
}
