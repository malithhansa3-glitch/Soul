package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.DefaultCatalog
import com.example.data.MembershipPackage
import com.example.data.StoreRepository
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePrefs
import com.example.i18n.SoulStrings
import com.example.i18n.stringsFor
import com.example.ui.SoulViewModel
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ReceiptViewerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrderFormScreen
import com.example.ui.screens.StoreHomeScreen
import com.example.ui.screens.SupportProfileScreen
import com.example.ui.theme.SoulCarbon
import com.example.ui.theme.SoulCrimsonGlow
import com.example.ui.theme.SoulCrimsonTint
import com.example.ui.theme.SoulMuted
import com.example.ui.theme.SoulObsidian
import com.example.ui.theme.SoulSilver
import com.example.ui.theme.SoulTopUpTheme
import com.example.ui.theme.SoulWhite
import com.example.util.WhatsAppHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoulTopUpApp()
        }
    }
}

private enum class MainTab { STORE, ORDERS, ADMIN, SUPPORT }

private sealed interface SubScreen {
    data object None : SubScreen
    data class OrderForm(val pkg: MembershipPackage) : SubScreen
    data class Confirmation(val order: TopUpOrder) : SubScreen
}

@Composable
private fun SoulTopUpApp() {
    val context = LocalContext.current
    var language by remember { mutableStateOf(LanguagePrefs.load(context)) }
    val strings = remember(language) { stringsFor(language) }
    val toggleLanguage = {
        val next = if (language == AppLanguage.EN) AppLanguage.SI else AppLanguage.EN
        language = next
        LanguagePrefs.save(context, next)
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val credentialManager = remember { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    SoulTopUpTheme(isSinhala = language == AppLanguage.SI) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                language = language,
                strings = strings,
                onToggleLanguage = toggleLanguage,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        } else {
            key(user.uid) {
                AuthenticatedSoulShell(
                    currentUserId = user.uid,
                    currentUserEmail = user.email ?: "",
                    language = language,
                    strings = strings,
                    onToggleLanguage = toggleLanguage,
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { currentUser = null },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSoulShell(
    currentUserId: String,
    currentUserEmail: String,
    language: AppLanguage,
    strings: SoulStrings,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: SoulViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SoulViewModel(
                    repository = StoreRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                )
            }
        },
    )

    val packagesState by viewModel.packagesState.collectAsStateWithLifecycle()
    val storeConfig by viewModel.storeConfigState.collectAsStateWithLifecycle()
    val myOrdersState by viewModel.myOrdersState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()
    val orderError by viewModel.orderError.collectAsStateWithLifecycle()
    val adminBusy by viewModel.adminBusy.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val receiptModalState by viewModel.receiptModalState.collectAsStateWithLifecycle()

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            viewModel.consumeToast()
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.STORE) }
    var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }

    val packages = (packagesState as? UiState.Success)?.data ?: DefaultCatalog.packages

    val navItems = remember(isAdmin, strings) {
        buildList {
            add(NavEntry(MainTab.STORE, strings.navStore, Icons.Filled.Storefront, Icons.Outlined.Storefront))
            add(NavEntry(MainTab.ORDERS, strings.navOrders, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong))
            if (isAdmin) {
                add(NavEntry(MainTab.ADMIN, strings.navAdmin, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings))
            }
            add(NavEntry(MainTab.SUPPORT, strings.navSupport, Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SoulObsidian),
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = SoulObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SoulTopHeader(
                    language = language,
                    strings = strings,
                    onToggleLanguage = onToggleLanguage,
                )
            },
            bottomBar = {
                if (!useRail && subScreen is SubScreen.None) {
                    NavigationBar(
                        containerColor = SoulCarbon,
                        contentColor = SoulWhite,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = item.tab; subScreen = SubScreen.None },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SoulCrimsonGlow,
                                    selectedTextColor = SoulCrimsonGlow,
                                    indicatorColor = SoulCrimsonTint,
                                    unselectedIconColor = SoulMuted,
                                    unselectedTextColor = SoulMuted,
                                ),
                                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (subScreen !is SubScreen.None || useRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
            ) {
                if (useRail && subScreen is SubScreen.None) {
                    NavigationRail(
                        containerColor = SoulCarbon,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        navItems.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = item.tab; subScreen = SubScreen.None },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SoulCrimsonGlow,
                                    selectedTextColor = SoulCrimsonGlow,
                                    indicatorColor = SoulCrimsonTint,
                                    unselectedIconColor = SoulMuted,
                                    unselectedTextColor = SoulMuted,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when (val activeSub = subScreen) {
                        is SubScreen.OrderForm -> OrderFormScreen(
                            selectedPackage = activeSub.pkg,
                            storeConfig = storeConfig,
                            strings = strings,
                            isSubmitting = isSubmitting,
                            serverError = orderError,
                            onBack = {
                                viewModel.clearOrderError()
                                subScreen = SubScreen.None
                            },
                            onClearError = { viewModel.clearOrderError() },
                            onSubmit = { orderRef, uid, name, phone, method, payRef, b64, mime ->
                                viewModel.submitOrder(
                                    orderRef = orderRef,
                                    selectedPackage = activeSub.pkg,
                                    playerUid = uid,
                                    playerName = name,
                                    whatsappNumber = phone,
                                    paymentMethod = method,
                                    paymentRef = payRef,
                                    receiptBase64 = b64,
                                    receiptMimeType = mime,
                                    onSuccess = { order ->
                                        subScreen = SubScreen.Confirmation(order)
                                    },
                                )
                            },
                        )

                        is SubScreen.Confirmation -> OrderConfirmationScreen(
                            order = activeSub.order,
                            storeConfig = storeConfig,
                            strings = strings,
                            onViewMyOrders = {
                                subScreen = SubScreen.None
                                currentTab = MainTab.ORDERS
                            },
                            onBackToStore = {
                                subScreen = SubScreen.None
                                currentTab = MainTab.STORE
                            },
                        )

                        SubScreen.None -> when (currentTab) {
                            MainTab.STORE -> StoreHomeScreen(
                                packages = packages,
                                strings = strings,
                                onSelectPackage = { pkg ->
                                    viewModel.clearOrderError()
                                    subScreen = SubScreen.OrderForm(pkg)
                                },
                                onContactWhatsApp = {
                                    WhatsAppHelper.openWhatsApp(
                                        context,
                                        storeConfig.whatsappNumber,
                                        "Hello Soul Top Up Store! I would like to buy a Free Fire membership.",
                                    )
                                },
                            )

                            MainTab.ORDERS -> MyOrdersScreen(
                                ordersState = myOrdersState,
                                storeConfig = storeConfig,
                                strings = strings,
                                onBrowsePackages = { currentTab = MainTab.STORE },
                                onViewReceipt = { orderId -> viewModel.openReceipt(orderId) },
                            )

                            MainTab.ADMIN -> AdminPanelScreen(
                                isAdmin = isAdmin,
                                ordersState = adminOrdersState,
                                packages = packages,
                                storeConfig = storeConfig,
                                isBusy = adminBusy,
                                strings = strings,
                                onViewReceipt = { orderId -> viewModel.openReceipt(orderId) },
                                onUpdateOrderStatus = { id, status, verified, note ->
                                    viewModel.updateOrderStatus(id, status, verified, note, strings.savedSuccess)
                                },
                                onSavePackage = { pkg ->
                                    viewModel.savePackage(pkg, strings.savedSuccess)
                                },
                                onSaveConfig = { cfg ->
                                    viewModel.saveStoreConfig(cfg, strings.savedSuccess)
                                },
                                onSeedDefaults = {
                                    viewModel.seedDefaults(strings.savedSuccess)
                                },
                            )

                            MainTab.SUPPORT -> SupportProfileScreen(
                                userEmail = currentUserEmail,
                                isAdmin = isAdmin,
                                storeConfig = storeConfig,
                                language = language,
                                strings = strings,
                                onToggleLanguage = onToggleLanguage,
                                onOpenAdmin = { currentTab = MainTab.ADMIN },
                                onSignOut = onSignOut,
                            )
                        }
                    }
                }
            }
        }
    }

    if (receiptModalState != null) {
        ReceiptViewerDialog(
            state = receiptModalState!!,
            strings = strings,
            onDismiss = { viewModel.dismissReceipt() },
        )
    }
}

@Composable
private fun SoulTopHeader(
    language: AppLanguage,
    strings: SoulStrings,
    onToggleLanguage: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SoulCarbon)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            BrandLogoMark(sizeDp = 38)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = strings.brandTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SoulWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.brandSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SoulCrimsonGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        LanguageTogglePill(
            currentLanguage = language,
            onToggle = onToggleLanguage,
        )
    }
}

private data class NavEntry(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
