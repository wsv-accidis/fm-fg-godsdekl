package se.accidis.fmfg.app

import android.app.Application
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import se.accidis.fmfg.app.export.ExportFile
import se.accidis.fmfg.app.services.DocumentsRepository
import se.accidis.fmfg.app.services.MaterialsRepository
import se.accidis.fmfg.app.services.Preferences
import se.accidis.fmfg.app.utils.ValueHelper
import timber.log.Timber
import java.util.Locale

/**
 * Application class owning app-scoped repositories and startup initialization.
 */
class FmFgApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val preferences: Preferences by lazy { Preferences(applicationContext) }
    val materialsRepository: MaterialsRepository by lazy { MaterialsRepository(applicationContext) }
    val documentsRepository: DocumentsRepository by lazy {
        DocumentsRepository(applicationContext, preferences)
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        ValueHelper.initializeLocale(Locale.forLanguageTag("sv-SE"))
        applicationScope.launch(Dispatchers.IO) {
            ExportFile.cleanUpOldExports(applicationContext)
        }
    }
}

val Context.fmFgApplication: FmFgApplication
    get() = applicationContext as FmFgApplication
