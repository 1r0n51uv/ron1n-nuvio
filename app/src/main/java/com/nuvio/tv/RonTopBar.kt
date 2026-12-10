package com.nuvio.tv

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.nuvio.tv.ui.navigation.NuvioNavHost
import com.nuvio.tv.ui.navigation.Screen as S
import com.nuvio.tv.ui.theme.NuvioTheme

/**
 * ron1n-tv: la nostra barra in alto al posto del menu laterale di Nuvio.
 * Testo: Home, Film, Serie, TV, Sport, Calendario. Solo icona: Cerca, Impostazioni.
 *
 * Su dalla pagina porta alla barra, Giù dalla barra torna alla pagina. Indietro su una pagina
 * della barra porta alla barra; Indietro sulla barra chiude l'app (come il menu di Nuvio).
 */
@Composable
internal fun RonTopBarScaffold(
    longPressBackHeld: MutableState<Boolean>,
    navController: NavHostController,
    startDestination: String,
    currentRoute: String?,
    rootRoutes: Set<String>,
    items: List<DrawerItem>,
    selectedRoute: String?,
    onNavigate: (String) -> Unit,
    onExitApp: () -> Unit
) {
    val liveTvFullscreen by com.nuvio.tv.livetv.ui.LiveTvFullscreen.active.collectAsState()
    val showBar = currentRoute in rootRoutes && !liveTvFullscreen &&
        !com.nuvio.tv.livetv.ui.LiveTvFullscreen.pending
    val requesters = remember(items.map { it.route }) { items.associate { it.route to FocusRequester() } }
    val contentFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var barHasFocus by remember { mutableStateOf(false) }
    var pendingBarFocus by remember { mutableStateOf(false) }

    LaunchedEffect(pendingBarFocus, showBar) {
        if (!pendingBarFocus || !showBar) return@LaunchedEffect
        val target = requesters[selectedRoute] ?: requesters[items.firstOrNull()?.route]
        repeat(10) {
            repeat(2) { withFrameNanos { } }
            if (target != null && runCatching { target.requestFocus() }.getOrDefault(false)) {
                pendingBarFocus = false
                return@LaunchedEffect
            }
        }
        pendingBarFocus = false
    }

    BackHandler(enabled = showBar && !barHasFocus) {
        if (longPressBackHeld.value) return@BackHandler
        pendingBarFocus = true
    }
    BackHandler(enabled = showBar && barHasFocus) {
        if (longPressBackHeld.value) return@BackHandler
        onExitApp()
    }

    Column(modifier = Modifier.fillMaxSize().background(NuvioTheme.colors.Background)) {
        if (showBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 48.dp)
                    .onFocusChanged { barHasFocus = it.hasFocus }
                    .onKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionDown) {
                            if (!focusManager.moveFocus(FocusDirection.Down)) {
                                runCatching { contentFocusRequester.requestFocus() }
                            }
                            true
                        } else false
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ron1n",
                    color = NuvioTheme.colors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(end = 28.dp)
                )
                items.forEach { item ->
                    if (item.pinnedBottom && items.indexOf(item) == items.indexOfFirst { it.pinnedBottom }) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    RonTopBarButton(
                        item = item,
                        selected = item.route == selectedRoute,
                        requester = requesters.getValue(item.route),
                        onClick = {
                            onNavigate(item.route)
                            navigateToDrawerRoute(navController, currentRoute, item.route)
                        }
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .onPreviewKeyEvent { e ->
                    if (e.key == Key.Back && longPressBackHeld.value) {
                        if (e.type == KeyEventType.KeyUp) longPressBackHeld.value = false
                        true
                    } else false
                }
                .onKeyEvent { e ->
                    // Su che la pagina non usa: alla barra.
                    if (showBar && e.type == KeyEventType.KeyDown && e.key == Key.DirectionUp) {
                        if (!focusManager.moveFocus(FocusDirection.Up)) pendingBarFocus = true
                        true
                    } else false
                }
        ) {
            CompositionLocalProvider(
                LocalSidebarExpanded provides false,
                LocalRootContentInset provides 0.dp,
                LocalForkPageInset provides 0.dp,
                LocalContentFocusRequester provides contentFocusRequester,
                LocalOpenSidebar provides { pendingBarFocus = true }
            ) {
                NuvioNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    hideBuiltInHeaders = false,
                    discoverIsRoot = true
                )
            }
        }
    }
}

@Composable
private fun RonTopBarButton(
    item: DrawerItem,
    selected: Boolean,
    requester: FocusRequester,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val iconOnly = item.pinnedBottom
    val bg by animateColorAsState(
        when {
            focused -> NuvioTheme.colors.TextPrimary
            selected -> NuvioTheme.colors.FocusBackground
            else -> Color.Transparent
        },
        label = "ronTopBarBg"
    )
    val fg by animateColorAsState(
        when {
            focused -> NuvioTheme.colors.Background
            selected -> NuvioTheme.colors.TextPrimary
            else -> NuvioTheme.colors.TextSecondary
        },
        label = "ronTopBarFg"
    )
    Box(
        modifier = Modifier
            .focusRequester(requester)
            .onFocusChanged { focused = it.isFocused }
            .background(bg, if (iconOnly) CircleShape else RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = item.label
                role = Role.Tab
                this.selected = selected
            }
            .then(if (iconOnly) Modifier.size(44.dp) else Modifier.height(44.dp).padding(horizontal = 18.dp)),
        contentAlignment = Alignment.Center
    ) {
        val icon: ImageVector? = item.icon
        if (iconOnly && icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(24.dp))
        } else {
            Text(
                text = item.label,
                color = fg,
                fontSize = 18.sp,
                fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
        if (item.badge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .background(Color(0xFFE53935), CircleShape)
            )
        }
    }
}

/** Le voci della barra, nell'ordine deciso. Le ultime due (pinnedBottom) sono solo icona, a destra. */
internal fun ronTopBarItems(recordingNow: Boolean): List<DrawerItem> = listOf(
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Home.route, label = "Home"),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Films.route, label = "Film"),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.SeriesPage.route, label = "Serie"),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.LiveTv.route, label = "TV", badge = recordingNow),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Sports.route, label = "Sport"),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Calendar.route, label = "Calendario"),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Search.route, label = "Cerca", icon = Icons.Default.Search, pinnedBottom = true),
    DrawerItem(route = com.nuvio.tv.ui.navigation.Screen.Settings.route, label = "Impostazioni", icon = Icons.Default.Settings, pinnedBottom = true)
)

/** ron1n-tv: le stesse voci nella barra laterale di Nuvio (con icone); Impostazioni in fondo. */
internal fun ronSidebarItems(recordingNow: Boolean): List<DrawerItem> {
    return listOf(
        DrawerItem(route = S.Home.route, label = "Home", icon = Icons.Default.Home),
        DrawerItem(route = S.Films.route, label = "Film", icon = Icons.Default.Movie),
        DrawerItem(route = S.SeriesPage.route, label = "Serie", icon = Icons.Default.Tv),
        DrawerItem(route = S.LiveTv.route, label = "TV", icon = Icons.Default.LiveTv, badge = recordingNow),
        DrawerItem(route = S.Sports.route, label = "Sport", icon = Icons.Default.EmojiEvents),
        DrawerItem(route = S.Calendar.route, label = "Calendario", icon = Icons.Default.CalendarMonth),
        DrawerItem(route = S.Search.route, label = "Cerca", iconRes = R.raw.sidebar_search),
        DrawerItem(route = S.Settings.route, label = "Impostazioni", iconRes = R.raw.sidebar_settings, pinnedBottom = true)
    )
}
// misura build incrementale 3
