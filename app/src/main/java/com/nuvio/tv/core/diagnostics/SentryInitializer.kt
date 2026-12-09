package com.nuvio.tv.core.diagnostics

import android.app.Application
import com.nuvio.tv.data.local.SentrySettingsDataStore

/** ron1n-tv: nessuna segnalazione di crash né telemetria. Resta la classe così le chiamate di Nuvio non cambiano. */
object SentryInitializer {
    @Suppress("UNUSED_PARAMETER")
    fun start(application: Application, settings: SentrySettingsDataStore) = Unit
}
