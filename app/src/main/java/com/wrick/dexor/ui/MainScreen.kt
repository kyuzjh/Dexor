package com.wrick.dexor.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wrick.dexor.R
import com.wrick.dexor.model.AppInfo
import com.wrick.dexor.model.COMPILE_MODES
import com.wrick.dexor.model.InstallSource
import com.wrick.dexor.model.PrivilegeMethod
import com.wrick.dexor.model.PrivilegeState
import com.wrick.dexor.model.SortMode
import com.wrick.dexor.ui.theme.DexorDimensions
import com.wrick.dexor.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    windowSizeClass: WindowSizeClass? = null
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()
    val selectedApps by viewModel.selectedApps.collectAsState()
    val batchProgress by viewModel.batchProgress.collectAsState()
    val privilegeState by viewModel.privilegeState.collectAsState()
    val privilegeMethod by viewModel.privilegeMethod.collectAsState()
    val currentSort by viewModel.sortMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val snackMessage by viewModel.snackMessage.collectAsState()

    // Persistent scroll state and pager state for User and System tabs
    val userListState = rememberLazyListState()
    val sysListState = rememberLazyListState()
    // Hoisted at MainScreen level so tab selection is NEVER lost when navigating to/from detail screen
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var detailOriginPage by rememberSaveable { mutableIntStateOf(0) }

    // Single app detail state
    val detailApp by viewModel.detailApp.collectAsState()
    val isCompilingDetail by viewModel.isCompilingDetail.collectAsState()
    val showSettingsDialog by viewModel.showSettingsDialog.collectAsState()

    var showBatchSheet by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackMessage) {
        snackMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearSnack()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadApps()
    }

    val isTwoPane = windowSizeClass != null &&
            (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded)

    if (isTwoPane) {
        TwoPaneLayout(
            viewModel = viewModel,
            isLoading = isLoading,
            isSelectionMode = isSelectionMode,
            selectedApps = selectedApps,
            detailApp = detailApp,
            isCompilingDetail = isCompilingDetail,
            privilegeState = privilegeState,
            privilegeMethod = privilegeMethod,
            currentSort = currentSort,
            searchQuery = searchQuery,
            userListState = userListState,
            sysListState = sysListState,
            pagerState = pagerState,
            showSearch = showSearch,
            onToggleSearch = { showSearch = !showSearch },
            showSortMenu = showSortMenu,
            onToggleSortMenu = { showSortMenu = it },
            onOpenBatch = { showBatchSheet = true },
            showSettings = showSettingsDialog,
            onCloseSettings = { viewModel.closeSettingsDialog() }
        )
    } else {
        // Cache the active detail app reference so the outgoing exit transition always renders AppDetailScreen
        var activeDetailApp by remember { mutableStateOf(detailApp) }
        LaunchedEffect(detailApp) {
            if (detailApp != null) {
                activeDetailApp = detailApp
            }
        }

        val screenState = when {
            showSettingsDialog -> "SETTINGS"
            detailApp != null -> "DETAIL"
            else -> "LIST"
        }

        AnimatedContent(
            targetState = screenState,
            transitionSpec = {
                if (targetState == "SETTINGS" || targetState == "DETAIL") {
                    (slideInHorizontally(initialOffsetX = { it }) + fadeIn())
                        .togetherWith(slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut())
                } else {
                    (slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn())
                        .togetherWith(slideOutHorizontally(targetOffsetX = { it }) + fadeOut())
                }
            },
            label = "ScreenTransition"
        ) { state ->
            when (state) {
                "SETTINGS" -> {
                    SettingsScreen(
                        privilegeMethod = privilegeMethod,
                        privilegeState = privilegeState,
                        onRequestPermission = { viewModel.requestPrivilege() },
                        onRefreshPrivilege = { viewModel.refreshPrivilegeState() },
                        onSelectMethod = { viewModel.setPrivilegeMethod(it) },
                        onBack = { viewModel.closeSettingsDialog() }
                    )
                }
                "DETAIL" -> {
                    val appToShow = detailApp ?: activeDetailApp
                    if (appToShow != null) {
                        AppDetailScreen(
                            app = appToShow,
                            isCompiling = isCompilingDetail,
                            isPrivilegeReady = privilegeState == PrivilegeState.READY,
                            onRequestPermission = { viewModel.requestPrivilege() },
                            onBack = { viewModel.closeAppDetail() },
                            onCompile = { mode -> viewModel.compileApp(appToShow.packageName, mode) },
                            showBackButton = true
                        )
                    }
                }
                else -> {
                    SinglePaneList(
                        viewModel = viewModel,
                        isLoading = isLoading,
                        isSelectionMode = isSelectionMode,
                        selectedApps = selectedApps,
                        privilegeState = privilegeState,
                        privilegeMethod = privilegeMethod,
                        currentSort = currentSort,
                        searchQuery = searchQuery,
                        userListState = userListState,
                        sysListState = sysListState,
                        pagerState = pagerState,
                        onOpenDetailWithOrigin = { app, originPage ->
                            detailOriginPage = originPage
                            viewModel.openAppDetail(app)
                        },
                        showSearch = showSearch,
                        onToggleSearch = { showSearch = !showSearch },
                        showSortMenu = showSortMenu,
                        onToggleSortMenu = { showSortMenu = it },
                        onOpenBatch = { showBatchSheet = true }
                    )
                }
            }
        }
    }

    // --- Batch Modal Bottom Sheet ---
    if (showBatchSheet) {
        CompilationBottomSheet(
            appName = null,
            batchCount = selectedApps.size,
            onDismissRequest = { showBatchSheet = false },
            onCompileModeSelected = { mode ->
                showBatchSheet = false
                viewModel.compileBatch(mode)
            }
        )
    }

    // --- Batch progress dialog ---
    if (batchProgress != null) {
        val (current, total, pkg) = batchProgress!!
        val modeEst = COMPILE_MODES.firstOrNull()?.estimatedSecondsPerApp ?: 15
        val remaining = (total - current) * modeEst

        AlertDialog(
            onDismissRequest = { },
            title = { Text(stringResource(R.string.batch_progress_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    Text(
                        stringResource(R.string.batch_progress_count, current, total),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(pkg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF90A4AE))
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = current.toFloat() / total.toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF2196F3)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.batch_progress_remaining, remaining),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78909C)
                    )
                }
            },
            confirmButton = {},
            containerColor = Color(0xFF131720)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun SinglePaneList(
    viewModel: MainViewModel,
    isLoading: Boolean,
    isSelectionMode: Boolean,
    selectedApps: Set<String>,
    privilegeState: PrivilegeState,
    privilegeMethod: PrivilegeMethod,
    currentSort: SortMode,
    searchQuery: String,
    userListState: LazyListState,
    sysListState: LazyListState,
    pagerState: PagerState,
    onOpenDetailWithOrigin: (AppInfo, Int) -> Unit,
    showSearch: Boolean,
    onToggleSearch: () -> Unit,
    showSortMenu: Boolean,
    onToggleSortMenu: (Boolean) -> Unit,
    onOpenBatch: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "refreshAnim")
    val refreshRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refreshRotation"
    )

    val coroutineScope = rememberCoroutineScope()

    // Precomputed sublists from ViewModel on Dispatchers.Default (zero in-composition filtering)
    val userList by viewModel.userApps.collectAsState()
    val sysList by viewModel.systemApps.collectAsState()

    val showScrollToTop by remember(pagerState.currentPage) {
        derivedStateOf {
            val state = if (pagerState.currentPage == 0) userListState else sysListState
            state.firstVisibleItemIndex > 3
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSelectionMode) {
                        Text(stringResource(R.string.selected_count, selectedApps.size), style = MaterialTheme.typography.titleLarge)
                    } else {
                        Text(
                            "DEXOR",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Color(0xFFECEFF1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(
                            onClick = { viewModel.deselectAll() },
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.Close, stringResource(R.string.action_cancel))
                        }
                    }
                },
                actions = {
                    if (!isSelectionMode) {
                        IconButton(
                            onClick = onToggleSearch,
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.Search, stringResource(R.string.action_search))
                        }

                        // Sort dropdown
                        Box {
                            IconButton(
                                onClick = { onToggleSortMenu(true) },
                                modifier = Modifier.size(DexorDimensions.minTouchTarget)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_sort),
                                    contentDescription = stringResource(R.string.cd_sort_options),
                                    tint = Color(0xFFECEFF1),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { onToggleSortMenu(false) }
                            ) {
                                SortMode.values().forEach { mode ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (mode) {
                                                    SortMode.NAME -> stringResource(R.string.sort_by_name)
                                                    SortMode.DEX_STATUS -> stringResource(R.string.sort_by_dex)
                                                    SortMode.SOURCE -> stringResource(R.string.sort_by_source)
                                                },
                                                color = if (currentSort == mode) Color(0xFF90CAF9) else Color.White,
                                                fontWeight = if (currentSort == mode) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            viewModel.setSortMode(mode)
                                            onToggleSortMenu(false)
                                        }
                                    )
                                }
                            }
                        }

                        // Settings & App Info
                        IconButton(
                            onClick = { viewModel.openSettingsDialog() },
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.cd_settings_about))
                        }

                        // Fast Scan Refresh with smooth rotating feedback
                        IconButton(
                            onClick = { viewModel.refreshApps() },
                            enabled = !isLoading,
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                modifier = Modifier.graphicsLayer {
                                    rotationZ = if (isLoading) refreshRotation else 0f
                                },
                                tint = if (isLoading) Color(0xFF90CAF9) else Color.White
                            )
                        }
                    } else {
                        TextButton(
                            onClick = {
                                val currentItems = if (pagerState.currentPage == 0) userList else sysList
                                viewModel.selectAll(currentItems.map { it.packageName })
                            },
                            modifier = Modifier.defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                        ) {
                            Text(stringResource(R.string.select_all), color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1115),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (isSelectionMode && selectedApps.isNotEmpty()) {
                Surface(
                    color = Color(0xFF131720),
                    tonalElevation = 8.dp
                ) {
                    Button(
                        onClick = onOpenBatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(DexorDimensions.spaceDefault)
                            .defaultMinSize(minHeight = DexorDimensions.minTouchTarget),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                        shape = RoundedCornerShape(DexorDimensions.cornerMedium)
                    ) {
                        Text(stringResource(R.string.batch_optimize_count, selectedApps.size), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showScrollToTop,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            val state = if (pagerState.currentPage == 0) userListState else sysListState
                            if (state.firstVisibleItemIndex > 12) {
                                state.scrollToItem(8)
                            }
                            state.animateScrollToItem(0)
                        }
                    },
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    containerColor = Color(0xFF2196F3),
                    contentColor = Color.White
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.scroll_to_top),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        containerColor = Color(0xFF090A0C)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Material 3 Styled Authorization Banner (Shizuku or Root)
            PrivilegeBanner(
                method = privilegeMethod,
                state = privilegeState,
                onGrant = { viewModel.requestPrivilege() },
                onRetry = { viewModel.refreshApps() }
            )

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Color(0xFF2196F3),
                    trackColor = Color.Transparent
                )
            }

            // Search Bar
            AnimatedVisibility(visible = showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DexorDimensions.spaceDefault, vertical = 6.dp),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color(0xFF263238),
                        focusedContainerColor = Color(0xFF131720),
                        unfocusedContainerColor = Color(0xFF131720)
                    ),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, stringResource(R.string.action_clear), tint = Color.White)
                            }
                        }
                    }
                )
            }

            // Material Design 3 Style Rounded & Coloured Header for User & System
            Surface(
                color = Color(0xFF0F1115),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DexorDimensions.spaceDefault, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabItems = listOf(
                        Pair(stringResource(R.string.tab_user_apps), userList.size),
                        Pair(stringResource(R.string.tab_system_apps), sysList.size)
                    )

                    tabItems.forEachIndexed { index, pair ->
                        val isSelected = pagerState.currentPage == index
                        val containerBg = if (isSelected) Color(0xFF1E3A5F) else Color(0xFF141A24)
                        val contentColor = if (isSelected) Color(0xFF90CAF9) else Color(0xFF78909C)
                        val borderColor = if (isSelected) Color(0xFF2196F3) else Color.Transparent

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(21.dp))
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                },
                            shape = RoundedCornerShape(21.dp),
                            color = containerBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pair.first,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = contentColor
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) Color(0xFF2196F3).copy(alpha = 0.35f) else Color(0xFF1E2430)
                                ) {
                                    Text(
                                        text = "${pair.second}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color(0xFFE3F2FD) else Color(0xFF90A4AE),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Horizontally Swipable Pager with 2 tabs: User (0) & System (1)
            HorizontalPager(
                state = pagerState,
                beyondBoundsPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val listForPage = if (page == 0) userList else sysList
                val listStateForPage = if (page == 0) userListState else sysListState

                if (isLoading && listForPage.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF90CAF9))
                            Spacer(Modifier.height(DexorDimensions.spaceMedium))
                            Text(stringResource(R.string.loading_packages), color = Color(0xFF90A4AE), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else if (listForPage.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_packages), color = Color(0xFF78909C), style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        state = listStateForPage,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = listForPage,
                            key = { it.packageName },
                            contentType = { "app_row" }
                        ) { app ->
                            val pkgName = app.packageName
                            val isSelected = selectedApps.contains(pkgName)
                            AppListItem(
                                app = app,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onClick = remember(pkgName, isSelectionMode, page) {
                                    {
                                        if (isSelectionMode) {
                                            viewModel.toggleAppSelection(pkgName)
                                        } else {
                                            onOpenDetailWithOrigin(app, page)
                                        }
                                    }
                                },
                                onLongClick = remember(pkgName, isSelectionMode) {
                                    {
                                        if (!isSelectionMode) {
                                            viewModel.toggleSelectionMode()
                                            viewModel.toggleAppSelection(pkgName)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TwoPaneLayout(
    viewModel: MainViewModel,
    isLoading: Boolean,
    isSelectionMode: Boolean,
    selectedApps: Set<String>,
    detailApp: AppInfo?,
    isCompilingDetail: Boolean,
    privilegeState: PrivilegeState,
    privilegeMethod: PrivilegeMethod,
    currentSort: SortMode,
    searchQuery: String,
    userListState: LazyListState,
    sysListState: LazyListState,
    pagerState: PagerState,
    showSearch: Boolean,
    onToggleSearch: () -> Unit,
    showSortMenu: Boolean,
    onToggleSortMenu: (Boolean) -> Unit,
    onOpenBatch: () -> Unit,
    showSettings: Boolean,
    onCloseSettings: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            SinglePaneList(
                viewModel = viewModel,
                isLoading = isLoading,
                isSelectionMode = isSelectionMode,
                selectedApps = selectedApps,
                privilegeState = privilegeState,
                privilegeMethod = privilegeMethod,
                currentSort = currentSort,
                searchQuery = searchQuery,
                userListState = userListState,
                sysListState = sysListState,
                pagerState = pagerState,
                onOpenDetailWithOrigin = { app, _ -> viewModel.openAppDetail(app) },
                showSearch = showSearch,
                onToggleSearch = onToggleSearch,
                showSortMenu = showSortMenu,
                onToggleSortMenu = onToggleSortMenu,
                onOpenBatch = onOpenBatch
            )
        }

        Divider(
            color = Color(0xFF1E2430),
            modifier = Modifier.fillMaxHeight().width(1.dp)
        )

        Box(modifier = Modifier.weight(1.2f).fillMaxHeight()) {
            if (showSettings) {
                SettingsScreen(
                    privilegeMethod = privilegeMethod,
                    privilegeState = privilegeState,
                    onRequestPermission = { viewModel.requestPrivilege() },
                    onRefreshPrivilege = { viewModel.refreshPrivilegeState() },
                    onSelectMethod = { viewModel.setPrivilegeMethod(it) },
                    onBack = onCloseSettings
                )
            } else if (detailApp != null) {
                AppDetailScreen(
                    app = detailApp,
                    isCompiling = isCompilingDetail,
                    isPrivilegeReady = privilegeState == PrivilegeState.READY,
                    onRequestPermission = { viewModel.requestPrivilege() },
                    onBack = { viewModel.closeAppDetail() },
                    onCompile = { mode -> viewModel.compileApp(detailApp.packageName, mode) },
                    showBackButton = false
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF090A0C)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            stringResource(R.string.placeholder_select_app),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF78909C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivilegeBanner(
    method: PrivilegeMethod,
    state: PrivilegeState,
    onGrant: () -> Unit,
    onRetry: () -> Unit
) {
    AnimatedVisibility(
        visible = state != PrivilegeState.READY,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        when (state) {
            PrivilegeState.READY -> { /* clean minimal UI when ready */ }
            PrivilegeState.NOT_AVAILABLE -> {
                Surface(
                    color = Color(0xFF2D1214),
                    shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DexorDimensions.spaceDefault, vertical = 6.dp)
                ) {
                    Row(
                        Modifier.padding(DexorDimensions.spaceMedium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = when (method) {
                                    PrivilegeMethod.SHIZUKU -> stringResource(R.string.banner_shizuku_not_running)
                                    PrivilegeMethod.ROOT -> stringResource(R.string.banner_root_unavailable)
                                },
                                color = Color(0xFFFF8A80),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (method) {
                                    PrivilegeMethod.SHIZUKU -> stringResource(R.string.banner_shizuku_start)
                                    PrivilegeMethod.ROOT -> stringResource(R.string.banner_root_install)
                                },
                                color = Color(0xFFFFCDD2),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            modifier = Modifier.defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                        ) {
                            Text(stringResource(R.string.action_retry), color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            PrivilegeState.NO_PERMISSION -> {
                Surface(
                    color = Color(0xFF2C1E12),
                    shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DexorDimensions.spaceDefault, vertical = 6.dp)
                ) {
                    Row(
                        Modifier.padding(DexorDimensions.spaceMedium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = when (method) {
                                    PrivilegeMethod.SHIZUKU -> stringResource(R.string.banner_shizuku_needed)
                                    PrivilegeMethod.ROOT -> stringResource(R.string.banner_root_needed)
                                },
                                color = Color(0xFFFFB74D),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (method) {
                                    PrivilegeMethod.SHIZUKU -> stringResource(R.string.banner_shizuku_grant_desc)
                                    PrivilegeMethod.ROOT -> stringResource(R.string.banner_root_grant_desc)
                                },
                                color = Color(0xFFFFE0B2),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = onGrant,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            modifier = Modifier.defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                        ) {
                            Text(stringResource(R.string.action_grant), color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

