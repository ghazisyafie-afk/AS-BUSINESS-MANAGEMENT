package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AppScreen
import com.example.data.model.FormatUtils
import com.example.data.remote.FirestoreBusinessRepository
import com.example.ui.components.AuroraBackground
import com.example.ui.components.BrandCard
import com.example.ui.components.BrandMarkLogo
import com.example.ui.components.EditRecordDialog
import com.example.ui.components.HeroDividerLine
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SaleScreen
import com.example.ui.screens.SettingScreen
import com.example.ui.screens.signOut
import com.example.ui.theme.ASBusinessTheme
import com.example.ui.theme.AsActiveBg
import com.example.ui.theme.AsBlackPanelDark
import com.example.ui.theme.AsLine
import com.example.ui.theme.AsLossRed
import com.example.ui.theme.AsScarlet
import com.example.ui.theme.AsTextSecondary
import com.example.ui.theme.AsWhitePrimary
import com.example.ui.theme.AsWhitePure
import com.example.ui.viewmodel.BusinessUiState
import com.example.ui.viewmodel.BusinessViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ASBusinessTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            ASBusinessApp(currentUser = user)
        }
    }
}

@Composable
fun ASBusinessApp(
    currentUser: FirebaseUser
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: BusinessViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = FirestoreBusinessRepository(app.applicationContext)
                BusinessViewModel(repo, currentUser.uid)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val dashboard by viewModel.dashboard.collectAsStateWithLifecycle()
    val report by viewModel.report.collectAsStateWithLifecycle()
    val sortedSales by viewModel.sortedSales.collectAsStateWithLifecycle()
    val sortedPurchases by viewModel.sortedPurchases.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val editingTarget by viewModel.editingTarget.collectAsStateWithLifecycle()
    val operationError by viewModel.operationError.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        viewModel.navigateTo(AppScreen.HOME)
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val csv = viewModel.buildCsvContent()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                viewModel.emitMessage(if (ok) "Laporan CSV berjaya dieksport." else "Gagal mengeksport CSV.")
            }
        }
    }

    val triggerExportCsv = {
        exportCsvLauncher.launch("AS_Business_Management_${FormatUtils.todayIso()}.csv")
    }
    val triggerSignOut = {
        signOut(credentialManager = credentialManager, scope = scope)
    }

    AuroraBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        Column {
                            HorizontalDivider(color = AsLine)
                            NavigationBar(
                                containerColor = AsBlackPanelDark,
                                contentColor = AsWhitePrimary,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                AppScreen.entries.forEach { screen ->
                                    val selected = currentScreen == screen
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(screen) },
                                        icon = {
                                            Icon(
                                                imageVector = screenIcon(screen),
                                                contentDescription = screen.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = screen.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    letterSpacing = 0.2.sp
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AsWhitePure,
                                            selectedTextColor = AsScarlet,
                                            indicatorColor = AsActiveBg,
                                            unselectedIconColor = AsTextSecondary,
                                            unselectedTextColor = AsTextSecondary
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${screen.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = AsBlackPanelDark,
                            contentColor = AsWhitePrimary,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AppScreen.entries.forEach { screen ->
                                    val selected = currentScreen == screen
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(screen) },
                                        icon = {
                                            Icon(
                                                imageVector = screenIcon(screen),
                                                contentDescription = screen.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = screen.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AsWhitePure,
                                            selectedTextColor = AsScarlet,
                                            indicatorColor = AsActiveBg,
                                            unselectedIconColor = AsTextSecondary,
                                            unselectedTextColor = AsTextSecondary
                                        ),
                                        modifier = Modifier.testTag("rail_nav_${screen.route}")
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        BrandTopHeader()

                        when (val state = uiState) {
                            is BusinessUiState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = AsScarlet)
                                        Text(
                                            text = "Menyegerakkan data awan...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AsTextSecondary
                                        )
                                    }
                                }
                            }

                            is BusinessUiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BrandCard(modifier = Modifier.widthIn(max = 500.dp)) {
                                        Text(
                                            text = "Sambungan Firebase Tergendala",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AsLossRed
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AsWhitePrimary
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        SecondaryOutlineButton(
                                            text = "Log keluar akaun Google",
                                            onClick = triggerSignOut,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            is BusinessUiState.Success -> {
                                val scrollState = rememberScrollState()
                                LaunchedEffect(currentScreen) {
                                    scrollState.scrollTo(0)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(scrollState),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = 920.dp)
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 16.dp)
                                    ) {
                                        AnimatedContent(
                                            targetState = currentScreen,
                                            transitionSpec = {
                                                fadeIn(animationSpec = tween(200)) togetherWith
                                                    fadeOut(animationSpec = tween(150))
                                            },
                                            label = "screen_transition"
                                        ) { screen ->
                                            when (screen) {
                                                AppScreen.HOME -> HomeScreen(
                                                    summary = dashboard,
                                                    isFromCache = snapshot.isFromCache,
                                                    hasPendingWrites = snapshot.hasPendingWrites,
                                                    onNavigate = { viewModel.navigateTo(it) }
                                                )
                                                AppScreen.SALE -> SaleScreen(
                                                    sales = sortedSales,
                                                    isSaving = isSaving,
                                                    isFromCache = snapshot.isFromCache,
                                                    hasPendingWrites = snapshot.hasPendingWrites,
                                                    operationError = operationError,
                                                    viewModel = viewModel
                                                )
                                                AppScreen.BUY -> BuyScreen(
                                                    purchases = sortedPurchases,
                                                    isSaving = isSaving,
                                                    isFromCache = snapshot.isFromCache,
                                                    hasPendingWrites = snapshot.hasPendingWrites,
                                                    operationError = operationError,
                                                    viewModel = viewModel
                                                )
                                                AppScreen.REPORT -> ReportScreen(
                                                    summary = report,
                                                    onSelectPeriod = { viewModel.setReportPeriod(it) },
                                                    onSelectReferenceDate = { viewModel.setReportReferenceDate(it) },
                                                    onExportCsv = triggerExportCsv
                                                )
                                                AppScreen.SETTING -> SettingScreen(
                                                    userEmail = currentUser.email,
                                                    userName = currentUser.displayName,
                                                    onExportCsv = triggerExportCsv,
                                                    onSignOut = triggerSignOut
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingTarget?.let { target ->
        EditRecordDialog(
            target = target,
            isSaving = isSaving,
            operationError = operationError,
            viewModel = viewModel
        )
    }
}

@Composable
private fun BrandTopHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrandMarkLogo(
                fontSize = 36.sp,
                letterSpacing = (-2.6).sp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AS BUSINESS MANAGEMENT",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = AsWhitePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "REKOD JUALAN & BELIAN HARIAN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = AsTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HeroDividerLine()
    }
}

private fun screenIcon(screen: AppScreen): ImageVector = when (screen) {
    AppScreen.HOME -> Icons.Rounded.Dashboard
    AppScreen.SALE -> Icons.Rounded.PointOfSale
    AppScreen.BUY -> Icons.Rounded.ShoppingBag
    AppScreen.REPORT -> Icons.Rounded.Assessment
    AppScreen.SETTING -> Icons.Rounded.Settings
}
