package com.nuvio.tv

import android.content.Context
import android.util.Log
import com.nuvio.tv.data.local.LayoutPreferenceDataStore
import com.nuvio.tv.domain.model.catalogTypeKey
import com.nuvio.tv.domain.repository.AddonRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ron1n-tv: cataloghi italiani in Home, una volta sola.
 *
 * Installa l'addon TMDB configurato in italiano (Di tendenza, Popolare, Ultime uscite per film e
 * serie), lo mette primo e toglie dalla Home le righe degli altri addon (restano installati e si
 * possono riattivare da Impostazioni → Righe della Home).
 */
@Singleton
class RonItalianCatalogs @Inject constructor(
    @ApplicationContext private val context: Context,
    private val addonRepository: AddonRepository,
    private val layoutPreferences: LayoutPreferenceDataStore,
    private val playerSettings: com.nuvio.tv.data.local.PlayerSettingsDataStore,
    private val homeLiveRows: dagger.Lazy<com.nuvio.tv.livetv.home.HomeLiveRows>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start() {
        val prefs = context.getSharedPreferences("ron1n", Context.MODE_PRIVATE)
        // Trailer nello sfondo in alto a destra (non nella card), una volta sola.
        if (!prefs.getBoolean(TRAILER_KEY, false)) scope.launch {
            runCatching {
                layoutPreferences.setFocusedPosterBackdropTrailerEnabled(true)
                layoutPreferences.setFocusedPosterBackdropTrailerPlaybackTarget(
                    com.nuvio.tv.domain.model.FocusedPosterTrailerPlaybackTarget.HERO_MEDIA
                )
                prefs.edit().putBoolean(TRAILER_KEY, true).apply()
            }
        }
        // Riga dei canali TV preferiti in Home, sopra i cataloghi (una volta sola).
        if (!prefs.getBoolean(FAV_CHANNELS_KEY, false)) scope.launch {
            runCatching {
                val rows = homeLiveRows.get()
                val has = rows.rows.first().any {
                    it.kind == com.nuvio.tv.livetv.home.HomeLiveRow.KIND_CHANNELS &&
                        it.source == com.nuvio.tv.livetv.model.ChannelGroup.FAVORITES
                }
                if (!has) rows.add(com.nuvio.tv.livetv.home.HomeLiveRow.channels(com.nuvio.tv.livetv.model.ChannelGroup.FAVORITES))
                prefs.edit().putBoolean(FAV_CHANNELS_KEY, true).apply()
            }
        }
        // Riga delle partite delle squadre che segui (questa settimana), una volta sola.
        if (!prefs.getBoolean(MY_GAMES_KEY, false)) scope.launch {
            runCatching {
                delay(3_000) // dopo la riga dei canali preferiti: così sta sopra
                val rows = homeLiveRows.get()
                val has = rows.rows.first().any {
                    it.kind == com.nuvio.tv.livetv.home.HomeLiveRow.KIND_SPORTS &&
                        it.source == com.nuvio.tv.livetv.home.HomeLiveRow.SPORTS_MINE
                }
                if (!has) rows.add(com.nuvio.tv.livetv.home.HomeLiveRow.sports(com.nuvio.tv.livetv.home.HomeLiveRow.SPORTS_MINE))
                prefs.edit().putBoolean(MY_GAMES_KEY, true).apply()
            }
        }
        // Riga "In arrivo" separata in Home, una volta sola.
        if (!prefs.getBoolean(UPCOMING_KEY, false)) scope.launch {
            runCatching {
                layoutPreferences.setContinueWatchingSortMode(com.nuvio.tv.domain.model.ContinueWatchingSortMode.SPLIT_UPCOMING)
                prefs.edit().putBoolean(UPCOMING_KEY, true).apply()
            }
        }
        // Serie: episodio successivo in automatico con la stessa fonte, precaricato verso la fine,
        // e se una fonte non parte si passa alla successiva. Una volta sola: poi decidono le Impostazioni.
        if (!prefs.getBoolean(PLAYBACK_KEY, false)) scope.launch {
            runCatching {
                playerSettings.setStreamAutoPlayNextEpisodeEnabled(true)
                playerSettings.setStreamAutoPlayPreferBingeGroupForNextEpisode(true)
                playerSettings.setStreamAutoPlayReuseBingeGroup(true)
                playerSettings.setStreamAutoPlayFallbackOnFailure(true)
                playerSettings.setPreloadNextEpisodeSources(true)
                prefs.edit().putBoolean(PLAYBACK_KEY, true).apply()
            }
        }
        if (prefs.getBoolean(DONE_KEY, false)) return
        scope.launch {
            // Dopo la sincronizzazione d'avvio, che potrebbe riscrivere la lista degli addon.
            delay(20_000)
            runCatching {
                addonRepository.addAddon(TMDB_IT_URL)
                val addons = withTimeoutOrNull(90_000) {
                    addonRepository.getInstalledAddons().first { list -> list.any { it.isOurs() } }
                } ?: return@launch
                val ours = addons.first { it.isOurs() }
                val others = addons.filter { !it.isOurs() }
                addonRepository.setAddonOrder(listOf(ours.baseUrl) + others.map { it.baseUrl })
                val disabled = layoutPreferences.disabledHomeCatalogKeys.first().toMutableSet()
                others.forEach { addon ->
                    addon.catalogs.forEach { c ->
                        disabled += "${addon.baseUrl}_${catalogTypeKey(c.rawType)}_${c.id}_${c.name}"
                    }
                }
                layoutPreferences.setDisabledHomeCatalogKeys(disabled.toList())
                prefs.edit().putBoolean(DONE_KEY, true).apply()
            }.onFailure { Log.w("RonItalianCatalogs", "Cataloghi italiani non impostati", it) }
        }
    }

    private fun com.nuvio.tv.domain.model.Addon.isOurs() =
        baseUrl.trimEnd('/').removeSuffix("/manifest.json").equals(TMDB_IT_BASE, ignoreCase = true)

    private companion object {
        const val DONE_KEY = "italian_catalogs_v1"
        const val TRAILER_KEY = "trailer_hero_v1"
        const val PLAYBACK_KEY = "series_playback_v1"
        const val UPCOMING_KEY = "upcoming_row_v1"
        const val FAV_CHANNELS_KEY = "fav_channels_row_v1"
        const val MY_GAMES_KEY = "my_games_row_v1"
        /** Addon TMDB (ElfHosted) in it-IT; la configurazione è compressa con lz-string nell'URL. */
        const val TMDB_IT_BASE = "https://tmdb.elfhosted.com/N4IgNghgdg5grhGBTEAuEBLALgWgJIAqIANCAMYRYRgD2MAzmgNqgYAmaIWAtmwEYA6LACckUNhlgkuATwAOKdNxoA3DClL0AFjQDueKAAka3RSLhIAvsVYd0PfkNHjJMaVnmKQ9JMPWNNHX0jEzNhC2tbTgdBLBo5d09OZTUNbyCDY1M0cysbTDsuXlj4xIVOHz8kAPS9TNCc8Lyo+2KBSCxqrDKvFPVpbTqQ7NRcyILoto6unorffwGM4bCIgF1NJAhhMi0AUSgIPjAkQtyQSyA"
        const val TMDB_IT_URL = "$TMDB_IT_BASE/manifest.json"
    }
}
