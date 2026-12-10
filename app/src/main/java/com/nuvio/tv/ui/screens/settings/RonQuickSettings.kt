package com.nuvio.tv.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuvio.tv.core.torrent.TorrentSettings
import com.nuvio.tv.core.torrent.TorrentSettingsData
import com.nuvio.tv.ui.theme.NuvioTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** ron1n-tv: le impostazioni che si cambiano più spesso, in cima alle Impostazioni. */
@HiltViewModel
internal class RonQuickSettingsViewModel @Inject constructor(
    private val torrentSettings: TorrentSettings
) : ViewModel() {
    val torrent: StateFlow<TorrentSettingsData> =
        torrentSettings.settings.stateIn(viewModelScope, SharingStarted.Eagerly, TorrentSettingsData())

    fun setTorrentSources(enabled: Boolean) = torrentSettings.setP2pEnabled(enabled)
}

@Composable
internal fun RonQuickSettingsContent(
    initialFocusRequester: FocusRequester?,
    viewModel: RonQuickSettingsViewModel = hiltViewModel()
) {
    val torrent by viewModel.torrent.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(NuvioTheme.spacing.md)
    ) {
        SettingsDetailHeader(
            title = "Impostazioni rapide",
            subtitle = "Quello che si cambia più spesso, a portata di mano"
        )
        SettingsGroupCard(modifier = Modifier.fillMaxWidth()) {
            SettingsToggleRow(
                title = "Fonti torrent",
                subtitle = if (torrent.p2pEnabled) "Attive: i torrent compaiono tra le fonti e si guardano in P2P"
                else "Spente: tra le fonti non compaiono torrent",
                checked = torrent.p2pEnabled,
                onToggle = { viewModel.setTorrentSources(!torrent.p2pEnabled) },
                modifier = if (initialFocusRequester != null) Modifier.focusRequester(initialFocusRequester) else Modifier
            )
        }
    }
}
