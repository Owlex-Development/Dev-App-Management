package com.owlex.devmanager.ui

import com.owlex.devmanager.ui.screens.notifications.AlertKind
import com.owlex.devmanager.ui.screens.notifications.NotificationsViewModel
import com.owlex.devmanager.ui.screens.notifications.NotificationsScreen
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import android.content.Context
import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.journeyapps.barcodescanner.ScanContract
import com.owlex.devmanager.ui.components.AppField
import com.owlex.devmanager.ui.components.BackdropState
import com.owlex.devmanager.ui.components.FieldIconButton
import com.owlex.devmanager.ui.components.LocalBackdrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.components.AppBottomSheet
import com.owlex.devmanager.ui.components.AppDialog
import com.owlex.devmanager.ui.components.AppListItem
import com.owlex.devmanager.ui.components.BottomNavBar
import com.owlex.devmanager.ui.components.BottomNavBarHeight
import com.owlex.devmanager.ui.components.LocalBottomBarInset
import com.owlex.devmanager.ui.components.NavBarItem
import com.owlex.devmanager.ui.components.pressScale
import com.owlex.devmanager.ui.screens.GalleryScreen
import com.owlex.devmanager.ui.screens.SettingsScreen
import com.owlex.devmanager.ui.screens.suppliers.SuppliersScreen
import com.owlex.devmanager.ui.screens.clients.ClientsScreen
import com.owlex.devmanager.ui.screens.pos.PosScreen
import com.owlex.devmanager.ui.screens.inventory.InventoryScreen
import com.owlex.devmanager.ui.splash.SplashOverlay
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize
import com.owlex.devmanager.ui.theme.MinTouch
import com.owlex.devmanager.ui.theme.appBackgroundBrush
import com.owlex.devmanager.update.UpdateState
import com.owlex.devmanager.update.UpdateViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val DrawerShift = 0.68f

/** Every page of the app. Root pages sit either in the bottom bar or in the side drawer. */
private enum class Page(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val iconSelected: Int = icon,
    val isRoot: Boolean = true,
) {
    Dashboard(R.string.nav_dashboard, R.drawable.ix_linear_element_3, R.drawable.ix_bold_element_3),
    Inventory(R.string.nav_inventory, R.drawable.ix_linear_box, R.drawable.ix_bold_box),
    Suppliers(R.string.nav_suppliers, R.drawable.ix_linear_truck, R.drawable.ix_bold_truck),
    Pos(R.string.nav_pos, R.drawable.ix_linear_receipt_2, R.drawable.ix_bold_receipt_2),
    Reports(R.string.nav_reports, R.drawable.ix_linear_chart_2, R.drawable.ix_bold_chart_2),
    Buyers(R.string.page_clients, R.drawable.ix_linear_profile_2user, R.drawable.ix_bold_profile_2user),
    Investors(R.string.page_investors, R.drawable.ix_linear_trend_up, R.drawable.ix_bold_trend_up),
    Settings(R.string.page_settings, R.drawable.ix_linear_setting_2, R.drawable.ix_bold_setting_2, isRoot = false),
    Notifications(R.string.page_notifications, R.drawable.ix_linear_notification, R.drawable.ix_bold_notification, isRoot = false),
    DesignSystem(R.string.page_gallery, R.drawable.ix_linear_color_swatch, isRoot = false),
    InvestorDetail(R.string.page_investor_detail, R.drawable.ix_linear_trend_up, R.drawable.ix_bold_trend_up, isRoot = false),
    Logs(R.string.page_logs, R.drawable.ix_linear_document_text, isRoot = false),
}

private val Roots = Page.entries.filter { it.isRoot }

/** Pages whose top bar offers the search field. */
private val Page.searchable: Boolean get() = this == Page.Inventory || this == Page.Suppliers || this == Page.Buyers || this == Page.Investors

/** Where the back arrow leads from a page that is not a root. */
private fun parentOf(page: Page, origin: Page): Page =
    when (page) {
        Page.DesignSystem, Page.Logs -> Page.Settings
        Page.InvestorDetail -> Page.Investors
        else -> origin
    }
private val DefaultBar = listOf(Page.Dashboard, Page.Inventory, Page.Suppliers, Page.Pos, Page.Reports)
private const val BarKey = "bar_pages"

private fun loadBar(prefs: SharedPreferences): List<Page> {
    val saved = prefs.getString(BarKey, null)?.split(",")?.mapNotNull { n -> Roots.firstOrNull { it.name == n } }
    return if (saved != null && saved.size == DefaultBar.size && saved.toSet().size == saved.size) saved else DefaultBar
}

/**
 * App shell: empty pages, a flat top bar, the floating bottom bar and a square side drawer opened
 * with a horizontal swipe. Long-pressing a bar icon swaps it with a drawer page (persisted).
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    themeId: String,
    colorOverrides: Map<String, String?>,
    onColorChange: (String, String?) -> Unit,
    onThemeChange: (String) -> Unit,
    updateVm: UpdateViewModel = hiltViewModel(),
) {
    val p = AppTheme.palette
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }
    var page by rememberSaveable { mutableStateOf(Page.Dashboard) }
    var barPages by remember { mutableStateOf(loadBar(prefs)) }
    var splashDone by rememberSaveable { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    // The root page a sub-page (Settings, Notifications) was opened from, so the back arrow returns there.
    var originPage by rememberSaveable { mutableStateOf(Page.Dashboard) }
    var investorId by rememberSaveable { mutableStateOf(0L) }
    var investorsTab by rememberSaveable { mutableStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val backdrop = remember { BackdropState() }
    var swapSlot by rememberSaveable { mutableStateOf<Int?>(null) }
    val swapPages = Roots.filter { it !in barPages }
    val drawerPages = swapPages + Page.Settings
    val notifVm: NotificationsViewModel = hiltViewModel()
    val notifications by notifVm.notifications.collectAsState()
    val drawer = remember { Animatable(0f) }
    val notifPermission = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    }
    val scanPrompt = stringResource(R.string.pf_scan_prompt)
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result -> result.contents?.let { query = it } }
    // How far the page slides to the right while the drawer is open.
    // In a right-to-left language the drawer sits on the right, so the page slides to the left.
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val dir = if (rtl) -1f else 1f
    val drawerPx = with(LocalDensity.current) { LocalConfiguration.current.screenWidthDp.dp.toPx() * DrawerShift }

    fun settle(open: Boolean) = scope.launch { drawer.animateTo(if (open) 1f else 0f, tween(260)) }

    fun go(target: Page) {
        if (!target.isRoot && page.isRoot) originPage = page
        page = target
        settle(false)
    }

    fun replaceSlot(slot: Int, newPage: Page) {
        val old = barPages[slot]
        barPages = barPages.toMutableList().also { it[slot] = newPage }
        if (page == old) page = newPage
        prefs.edit().putString(BarKey, barPages.joinToString(",") { it.name }).apply()
        swapSlot = null
    }

    BackHandler(enabled = drawer.value > 0.01f) { settle(false) }
    BackHandler(enabled = drawer.value <= 0.01f && !page.isRoot) { page = parentOf(page, originPage) }
    BackHandler(enabled = drawer.value <= 0.01f && searchOpen) { searchOpen = false; query = "" }
    LaunchedEffect(page) { if (!page.searchable) { searchOpen = false; query = "" } }

    val pageBg = p.bg
    val stripColor = p.pill
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val barInset = BottomNavBarHeight + 16.dp + navInset
    // The page behind the drawer or a sheet is blurred (fog), not darkened.
    val sheetBlur by animateDpAsState(if (backdrop.sheets > 0) 30.dp else 0.dp, tween(250), label = "sheetBlur")
    val blurRadius = sheetBlur

    CompositionLocalProvider(LocalBackdrop provides backdrop) {

    Box(
        Modifier
            .fillMaxSize()
            // The drawer sits behind the page, which slides aside like a card.
            .drawBehind { drawRect(androidx.compose.ui.graphics.lerp(pageBg, p.ink, drawer.value * drawer.value * (3f - 2f * drawer.value))) }
            .pointerInput(drawerPx, page.isRoot, dir) {
                // Sub-pages such as Settings have a back arrow and do not open the drawer by swiping.
                if (!page.isRoot) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = { settle(drawer.value > 0.5f) },
                    onDragCancel = { settle(drawer.value > 0.5f) },
                ) { change, dx ->
                    change.consume()
                    scope.launch { drawer.snapTo((drawer.value + dir * dx / drawerPx).coerceIn(0f, 1f)) }
                }
            },
    ) {
        if (drawer.value > 0.001f) {
            DrawerContent(
                pages = drawerPages, current = page, progress = drawer.value,
                modifier = Modifier.fillMaxHeight().width(with(LocalDensity.current) { drawerPx.toDp() }),
                onSelect = { go(it) },
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Eased so the page settles flat against the screen edge and no gap shows while closing.
                    val raw = drawer.value
                    val t = raw * raw * (3f - 2f * raw)
                    translationX = dir * drawerPx * t
                    val scale = 1f - 0.12f * t
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(if (rtl) 1f else 0f, 0.5f)
                    shape = RoundedCornerShape(32.dp * t)
                    clip = true
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                }
                .background(appBackgroundBrush()),
        ) {
        Box(Modifier.fillMaxSize().then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)) {
        Column(Modifier.fillMaxSize()) {
            if (page != Page.Pos) TopBar(
                page = page,
                searchOpen = searchOpen,
                query = query,
                onMenu = { settle(true) },
                onBack = { page = parentOf(page, originPage) },
                onQuery = { query = it },
                notificationCount = notifications.size,
                onNotifications = { go(Page.Notifications) },
                onSearchOpen = { searchOpen = true },
                onSearchClose = { searchOpen = false; query = "" },
                onScan = {
                    scanner.launch(portraitScanOptions(scanPrompt))
                },
            )
            CompositionLocalProvider(LocalBottomBarInset provides if (page.isRoot) barInset else 0.dp) {
                AnimatedContent(
                    targetState = page,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        when {
                            targetState.isRoot && initialState.isRoot ->
                                fadeIn(tween(240)) togetherWith fadeOut(tween(140))
                            !targetState.isRoot ->
                                (slideInHorizontally(tween(300)) { (it * dir / 6).toInt() } + fadeIn(tween(300))) togetherWith
                                    (slideOutHorizontally(tween(300)) { (-it * dir / 6).toInt() } + fadeOut(tween(160)))
                            else ->
                                (slideInHorizontally(tween(300)) { (-it * dir / 6).toInt() } + fadeIn(tween(300))) togetherWith
                                    (slideOutHorizontally(tween(300)) { (it * dir / 6).toInt() } + fadeOut(tween(160)))
                        }
                    },
                    label = "page",
                ) { current ->
                    when (current) {
                        Page.Dashboard -> com.owlex.devmanager.ui.screens.dashboard.DashboardScreen(
                            onOpenInventory = { page = Page.Inventory },
                            onOpenClients = { page = Page.Buyers },
                            onOpenSuppliers = { page = Page.Suppliers },
                            onOpenInvestors = { page = Page.Investors },
                            onOpenPos = { page = Page.Pos },
                        )
                        Page.Settings -> SettingsScreen(updateVm, onOpenDesignSystem = { go(Page.DesignSystem) }, onOpenLogs = { go(Page.Logs) })
                        Page.Logs -> com.owlex.devmanager.ui.screens.logs.LogsScreen()
                        Page.DesignSystem -> GalleryScreen(themeId, onThemeChange, colorOverrides, onColorChange)
                        Page.Inventory -> InventoryScreen(query = query)
                        Page.Suppliers -> SuppliersScreen(query = query)
                        Page.Buyers -> ClientsScreen(query = query)
                        Page.Investors -> com.owlex.devmanager.ui.screens.investors.InvestorsScreen(
                            query = query, tab = investorsTab, onTab = { investorsTab = it },
                            onOpenDetail = { investorId = it; go(Page.InvestorDetail) },
                        )
                        Page.InvestorDetail -> com.owlex.devmanager.ui.screens.investors.InvestorDetailScreen(investorId)
                        Page.Pos -> PosScreen()
                        Page.Notifications -> NotificationsScreen(notifications, onOpen = { n ->
                            // Jump straight to the item in its own page, with its name in the search field.
                            val target = if (n.kind == AlertKind.DEBT) Page.Suppliers else Page.Inventory
                            query = n.name
                            searchOpen = true
                            page = target
                        })
                        else -> Box(Modifier.fillMaxSize())
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = page.isRoot,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(320)) { it } + fadeIn(tween(320)),
            exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(160)),
        ) {
            BottomNavBar(
                items = barPages.map { NavBarItem(stringResource(it.title), it.icon, it.iconSelected) },
                selectedIndex = barPages.indexOf(page),
                onSelect = { go(barPages[it]) },
                onLongSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    swapSlot = it
                },
                modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        }

        // The phone status bar and the system navigation bar (back, home, recents) are white.
        Box(Modifier.align(Alignment.TopStart).fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(stripColor))
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars).background(stripColor))

        // Tapping the page while the drawer is open closes it.
        if (drawer.value > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        settle(false)
                    },
            )
        }
        }
    }

    swapSlot?.let { slot ->
        AppBottomSheet(
            onDismissRequest = { swapSlot = null },
            title = stringResource(R.string.bar_replace_title, stringResource(barPages[slot].title)),
        ) {
            Text(
                stringResource(R.string.bar_replace_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = p.muted,
            )
            swapPages.forEach { item ->
                AppListItem(
                    stringResource(item.title),
                    leadingIcon = item.icon,
                    showChevron = false,
                    onClick = { replaceSlot(slot, item) },
                )
            }
        }
    }

    AnimatedVisibility(visible = !splashDone, enter = fadeIn(tween(0)), exit = fadeOut(tween(450))) {
        SplashOverlay(onFinished = { splashDone = true })
    }

    }

    UpdateDialogs(updateVm)
}

@Composable
private fun TopBar(
    page: Page,
    searchOpen: Boolean,
    query: String,
    onMenu: () -> Unit,
    onBack: () -> Unit,
    onQuery: (String) -> Unit,
    notificationCount: Int,
    onNotifications: () -> Unit,
    onSearchOpen: () -> Unit,
    onSearchClose: () -> Unit,
    onScan: () -> Unit,
) {
    val p = AppTheme.palette
    val focus = remember { FocusRequester() }
    val searching = page.searchable && searchOpen
    LaunchedEffect(searching) { if (searching) focus.requestFocus() }
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().height(MinTouch + 16.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            searching -> BarIcon(R.drawable.ix_linear_arrow_left, R.string.a11y_back, onSearchClose)
            page.isRoot -> BarIcon(R.drawable.ix_linear_menu, R.string.menu_open, onMenu)
            else -> BarIcon(R.drawable.ix_linear_arrow_left, R.string.a11y_back, onBack)
        }
        if (searching) {
            AppField(
                value = query,
                onValueChange = onQuery,
                label = stringResource(R.string.search_hint),
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                inputModifier = Modifier.focusRequester(focus),
                leadingIcon = R.drawable.ix_linear_search_normal_1,
                trailing = {
                    Row {
                        if (query.isNotEmpty()) {
                            FieldIconButton(R.drawable.ix_linear_close_circle, stringResource(R.string.a11y_clear)) { onQuery("") }
                        }
                        FieldIconButton(R.drawable.ix_linear_scan_barcode, stringResource(R.string.pf_scan), onClick = onScan)
                    }
                },
            )
        } else {
            AnimatedContent(
                targetState = page.title,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "title",
            ) { title ->
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            if (page.searchable) BarIcon(R.drawable.ix_linear_search_normal_1, R.string.a11y_search, onSearchOpen)
            if (page.isRoot) BellIcon(notificationCount, onNotifications)
        }
    }
}

@Composable
private fun BarIcon(@DrawableRes icon: Int, @StringRes desc: Int, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.88f)
            .size(MinTouch)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), stringResource(desc), Modifier.size(IconSize.lg))
    }
}

/** Notification bell with a small count badge. */
@Composable
private fun BellIcon(count: Int, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source, 0.88f)
            .size(MinTouch)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ix_linear_notification), stringResource(R.string.a11y_notifications), Modifier.size(IconSize.lg))
        if (count > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 4.dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (count > 9) "9+" else count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

/** The page list behind the sliding page: a welcome header, then the page names arriving one after another. */
@Composable
private fun DrawerContent(
    pages: List<Page>,
    current: Page,
    progress: Float,
    onSelect: (Page) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = AppTheme.palette
    Column(
        modifier.statusBarsPadding().navigationBarsPadding().padding(start = 28.dp, end = 12.dp, top = 28.dp),
    ) {
        Staggered(progress, 0) {
            Column {
                Box(
                    Modifier.size(68.dp).background(p.onInk.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(R.string.app_name).take(1),
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = p.onInk,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.drawer_welcome), style = MaterialTheme.typography.bodyMedium, color = p.onInk.copy(alpha = 0.7f))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = p.onInk,
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        pages.forEachIndexed { index, item ->
            Staggered(progress, index + 1) {
                DrawerItem(
                    item,
                    selected = current == item || (item == Page.Settings && current == Page.DesignSystem) || (item == Page.Investors && current == Page.InvestorDetail),
                    onClick = { onSelect(item) },
                )
            }
        }
    }
}

/** Each entry fades and slides in a little later than the one before it as the drawer opens. */
@Composable
private fun Staggered(progress: Float, index: Int, content: @Composable () -> Unit) {
    val t = ((progress - 0.12f - index * 0.07f) / 0.4f).coerceIn(0f, 1f)
    val side = if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) 1f else -1f
    Box(Modifier.graphicsLayer { alpha = t; translationX = side * (1f - t) * 48.dp.toPx() }) { content() }
}

@Composable
private fun DrawerItem(page: Page, selected: Boolean, onClick: () -> Unit) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    val bg by animateColorAsState(if (selected) p.onInk.copy(alpha = 0.14f) else Color.Transparent, tween(200), label = "drawerItem")
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(bg, RoundedCornerShape(16.dp))
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            painterResource(if (selected) page.iconSelected else page.icon), null,
            Modifier.size(IconSize.lg), tint = p.onInk,
        )
        Text(
            stringResource(page.title), style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = p.onInk,
        )
    }
}

@Composable
private fun UpdateDialogs(vm: UpdateViewModel) {
    val state by vm.state.collectAsState()
    when (val s = state) {
        is UpdateState.Available -> AppDialog(
            title = stringResource(R.string.update_available_title),
            // Updates are mandatory: the dialog cannot be dismissed and has no skip button.
            onDismissRequest = {},
            confirmText = stringResource(R.string.update_now),
            onConfirm = { vm.download(s.info) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
                Text(stringResource(R.string.update_available_msg, s.info.versionName))
                ReleaseNotes(notes = s.info.notes)
            }
        }
        is UpdateState.Downloading -> AppDialog(
            title = stringResource(R.string.update_downloading),
            onDismissRequest = {},
        ) { LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth()) }
        is UpdateState.Ready -> AppDialog(
            title = stringResource(R.string.update_available_title),
            onDismissRequest = {},
            confirmText = stringResource(R.string.update_install),
            onConfirm = { vm.install(s.file) },
        ) { Text(stringResource(R.string.update_ready)) }
        else -> Unit
    }
}

@Composable
private fun ReleaseNotes(notes: String?) {
    if (notes.isNullOrBlank()) return
    val p = AppTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
        Text(stringResource(R.string.update_whats_new), style = MaterialTheme.typography.titleMedium)
        Text(
            text = notes.trim(),
            style = MaterialTheme.typography.bodyMedium,
            color = p.muted,
            maxLines = 12,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
