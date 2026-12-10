package com.nuvio.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.tv.material3.Text
import com.nuvio.tv.core.network.NetworkResult
import com.nuvio.tv.domain.model.CatalogRow
import com.nuvio.tv.domain.model.enabledAddons
import com.nuvio.tv.domain.repository.AddonRepository
import com.nuvio.tv.domain.repository.CatalogRepository
import com.nuvio.tv.ui.components.CatalogRowSection
import com.nuvio.tv.ui.theme.NuvioTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ron1n-tv: le pagine Film e Serie della barra. Al posto dei menu Tipo / Catalogo / Genere di
 * Scopri, una riga per ogni catalogo di quel tipo dei tuoi addon, come in Home.
 */
@HiltViewModel
class RonTypeRowsViewModel @Inject constructor(
    private val addonRepository: AddonRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {
    private val _rows = MutableStateFlow<List<CatalogRow>>(emptyList())
    val rows: StateFlow<List<CatalogRow>> = _rows
    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading
    private var loadedType: String? = null

    fun load(type: String) {
        if (loadedType == type) return
        loadedType = type
        viewModelScope.launch {
            val addons = runCatching { addonRepository.getInstalledAddons().first().enabledAddons() }.getOrDefault(emptyList())
            val wanted = addons.flatMap { addon ->
                addon.catalogs
                    .filter { it.apiType.equals(type, ignoreCase = true) }
                    .filter { c -> c.extra.none { it.isRequired } && c.extraRequired.isEmpty() }
                    .map { addon to it }
            }
            val order = wanted.mapIndexed { i, (a, c) -> "${a.id}|${c.id}" to i }.toMap()
            if (wanted.isEmpty()) _loading.value = false
            var pending = wanted.size
            wanted.forEach { (addon, catalog) ->
                launch {
                    runCatching {
                        catalogRepository.getCatalog(
                            addonBaseUrl = addon.baseUrl,
                            addonId = addon.id,
                            addonName = addon.displayName,
                            catalogId = catalog.id,
                            catalogName = RonCatalogNames.it(catalog.name),
                            type = catalog.apiType,
                            supportsSkip = catalog.extraSupported.any { it.equals("skip", true) } ||
                                catalog.extra.any { it.name.equals("skip", true) }
                        ).collect { r ->
                            if (r is NetworkResult.Success && r.data.items.isNotEmpty()) {
                                val row = r.data
                                _rows.value = (_rows.value.filterNot { it.addonId == row.addonId && it.catalogId == row.catalogId } + row)
                                    .sortedBy { order["${it.addonId}|${it.catalogId}"] ?: Int.MAX_VALUE }
                            }
                        }
                    }
                    pending--
                    if (pending <= 0) _loading.value = false
                }
            }
        }
    }
}

@Composable
fun RonTypeRowsScreen(
    type: String,
    onNavigateToDetail: (String, String, String) -> Unit,
    onSeeAll: (catalogId: String, addonId: String, type: String) -> Unit,
    viewModel: RonTypeRowsViewModel = hiltViewModel()
) {
    LaunchedEffect(type) { viewModel.load(type) }
    val rows by viewModel.rows.collectAsState()
    val loading by viewModel.loading.collectAsState()
    Box(Modifier.fillMaxSize().background(NuvioTheme.colors.Background)) {
        if (rows.isEmpty()) {
            Text(
                text = if (loading) "Carico i cataloghi…" else "Nessun catalogo di ${if (type == "movie") "film" else "serie"} negli addon attivi",
                color = NuvioTheme.colors.TextSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 32.dp, bottom = 48.dp)
            ) {
                items(rows, key = { "${it.addonId}|${it.catalogId}" }) { row ->
                    CatalogRowSection(
                        catalogRow = row,
                        onItemClick = onNavigateToDetail,
                        onSeeAll = { onSeeAll(row.catalogId, row.addonId, row.apiType) },
                        showCatalogTypeSuffix = false,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }
    }
}
