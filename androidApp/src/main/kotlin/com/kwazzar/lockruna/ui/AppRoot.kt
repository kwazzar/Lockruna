@file:Suppress("FunctionNaming", "LongMethod")

package com.kwazzar.lockruna.ui

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kwazzar.lockruna.R
import com.kwazzar.lockruna.application.sync.SyncNow
import com.kwazzar.lockruna.domain.auth.AuthStateStore
import com.kwazzar.lockruna.domain.core.Result
import com.kwazzar.lockruna.domain.error.AppError
import com.kwazzar.lockruna.domain.vault.VaultItemType
import com.kwazzar.lockruna.presentation.app.AppScreen
import com.kwazzar.lockruna.presentation.app.startScreen
import com.kwazzar.lockruna.presentation.auth.LoginStore
import com.kwazzar.lockruna.presentation.auth.RecoveryStore
import com.kwazzar.lockruna.presentation.auth.RegisterStore
import com.kwazzar.lockruna.presentation.auth.UnlockStore
import com.kwazzar.lockruna.presentation.session.SessionEffect
import com.kwazzar.lockruna.presentation.session.SessionIntent
import com.kwazzar.lockruna.presentation.session.SessionStore
import com.kwazzar.lockruna.presentation.vault.DevicesStore
import com.kwazzar.lockruna.presentation.vault.ItemDetailStore
import com.kwazzar.lockruna.presentation.vault.ItemEditStore
import com.kwazzar.lockruna.presentation.vault.SettingsStore
import com.kwazzar.lockruna.presentation.vault.VaultListStore
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

@Composable
fun AppRoot() {
    val koin = GlobalContext.get()
    val authStateStore = koin.get<AuthStateStore>()
    val sessionStore = remember { koin.get<SessionStore>() }
    val unlockStore = remember { koin.get<UnlockStore>() }
    val loginStore = remember { koin.get<LoginStore>() }
    val registerStore = remember { koin.get<RegisterStore>() }
    val recoveryStore = remember { koin.get<RecoveryStore>() }
    val vaultListStore = remember { koin.get<VaultListStore>() }
    val itemDetailStore = remember { koin.get<ItemDetailStore>() }
    val itemEditStore = remember { koin.get<ItemEditStore>() }
    val devicesStore = remember { koin.get<DevicesStore>() }
    val settingsStore = remember { koin.get<SettingsStore>() }
    val syncNow = remember { koin.get<SyncNow>() }
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf(AppScreen.UNLOCK) }
    var route by remember { mutableStateOf("list") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var syncJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    /** A failed sync is "offline" unless there is no account to sync. */
    fun syncMessageFor(result: Result<Unit, com.kwazzar.lockruna.domain.error.AppError>): String? = when (result) {
        is Result.Success -> null
        is Result.Failure -> if (result.error is AppError.Unauthorized) null else "Offline"
    }

    fun runSync() {
        syncJob?.cancel()
        syncJob = scope.launch {
            syncMessage = syncMessageFor(syncNow())
        }
    }

    /** A local save waits for the next keystroke to be over before it hits the network. */
    fun scheduleSync() {
        syncJob?.cancel()
        syncJob = scope.launch {
            kotlinx.coroutines.delay(SYNC_DEBOUNCE_MILLIS)
            syncMessage = syncMessageFor(syncNow())
        }
    }

    DisposableEffect(Unit) {
        onDispose { syncJob?.cancel() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    AppLifecycleEffects(sessionStore = sessionStore, onResume = { runSync() }, owner = lifecycleOwner)
    AppNetworkSync(onAvailable = { runSync() })
    LaunchedEffect(Unit) {
        val hasSession = authStateStore.loadSession() != null
        screen = startScreen(isLocked = true, hasSession = hasSession)
        sessionStore.effects.collect { effect ->
            when (effect) {
                is SessionEffect.Locked -> {
                    screen = startScreen(isLocked = true, hasSession = authStateStore.loadSession() != null)
                }
            }
        }
    }

    AppScreens(
        screen = screen,
        route = route,
        selectedId = selectedId,
        syncMessage = syncMessage,
        unlockStore = unlockStore,
        loginStore = loginStore,
        registerStore = registerStore,
        recoveryStore = recoveryStore,
        vaultListStore = vaultListStore,
        itemDetailStore = itemDetailStore,
        itemEditStore = itemEditStore,
        devicesStore = devicesStore,
        settingsStore = settingsStore,
        onUnlocked = {
            screen = AppScreen.VAULT
            route = "list"
            runSync()
        },
        onLoggedIn = {
            screen = AppScreen.VAULT
            route = "list"
        },
        onRegister = { screen = AppScreen.REGISTER },
        onRecovery = { screen = AppScreen.RECOVERY },
        onBackToLogin = { screen = AppScreen.LOGIN },
        onBackToVault = { screen = AppScreen.VAULT },
        onRegistered = {
            screen = AppScreen.VAULT
            route = "list"
        },
        onRecovered = {
            screen = AppScreen.VAULT
            route = "list"
        },
        onAccountDeleted = { screen = startScreen(isLocked = true, hasSession = false) },
        onOpenItem = { id ->
            selectedId = id
            route = "detail"
        },
        onNewItem = { route = "edit" },
        onDevices = { screen = AppScreen.DEVICES },
        onSettings = { screen = AppScreen.SETTINGS },
        onLockNow = { scope.launch { sessionStore.dispatch(SessionIntent.Lock) } },
        onSaved = {
            route = "list"
            scheduleSync()
        },
        onBack = { route = "list" },
    )
}

@Composable
private fun AppScreens(
    screen: AppScreen,
    route: String,
    selectedId: String?,
    syncMessage: String?,
    unlockStore: UnlockStore,
    loginStore: LoginStore,
    registerStore: RegisterStore,
    recoveryStore: RecoveryStore,
    vaultListStore: VaultListStore,
    itemDetailStore: ItemDetailStore,
    itemEditStore: ItemEditStore,
    devicesStore: DevicesStore,
    settingsStore: SettingsStore,
    onUnlocked: () -> Unit,
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    onRecovery: () -> Unit,
    onBackToLogin: () -> Unit,
    onBackToVault: () -> Unit,
    onRegistered: () -> Unit,
    onRecovered: () -> Unit,
    onAccountDeleted: () -> Unit,
    onOpenItem: (String) -> Unit,
    onNewItem: () -> Unit,
    onDevices: () -> Unit,
    onSettings: () -> Unit,
    onLockNow: () -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    when (screen) {
        AppScreen.UNLOCK -> UnlockScreen(unlockStore) { onUnlocked() }
        AppScreen.LOGIN -> LoginScreen(
            store = loginStore,
            onLoggedIn = onLoggedIn,
            onRegister = onRegister,
            onRecovery = onRecovery,
        )
        AppScreen.REGISTER -> RegisterScreen(registerStore, onRegistered, onBackToLogin)
        AppScreen.RECOVERY -> RecoveryScreen(recoveryStore, onRecovered, onBackToLogin)
        AppScreen.VAULT, AppScreen.DEVICES, AppScreen.SETTINGS -> {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    when (screen) {
                        AppScreen.DEVICES -> DevicesScreen(devicesStore, onBackToVault)
                        AppScreen.SETTINGS -> SettingsScreen(settingsStore, onAccountDeleted, onBackToVault, onLockNow)
                        else -> VaultRoutes(
                            route = route,
                            selectedId = selectedId,
                            vaultListStore = vaultListStore,
                            itemDetailStore = itemDetailStore,
                            itemEditStore = itemEditStore,
                            onOpenItem = onOpenItem,
                            onNewItem = onNewItem,
                            syncMessage = syncMessage,
                            onSaved = onSaved,
                            onBack = onBack,
                        )
                    }
                }
                DarkZenTabBar(current = screen, onSelect = { tab ->
                    when (tab) {
                        AppScreen.VAULT -> onBackToVault()
                        AppScreen.DEVICES -> onDevices()
                        else -> onSettings()
                    }
                })
            }
        }
    }
}

private data class TabSpec(val screen: AppScreen, val label: String, val icon: Int)

private val Tabs = listOf(
    TabSpec(AppScreen.VAULT, "Vault", R.drawable.ic_tab_lock),
    TabSpec(AppScreen.DEVICES, "Devices", R.drawable.ic_tab_devices),
    TabSpec(AppScreen.SETTINGS, "Settings", R.drawable.ic_tab_settings),
)

/**
 * iOS 26 tab bar: a floating glass capsule with a lighter capsule behind the
 * selected item, thin line icons and a small label. No Material indicator.
 */
@Composable
private fun DarkZenTabBar(current: AppScreen, onSelect: (AppScreen) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp)
            .padding(bottom = 6.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = TabBarSurface,
            border = BorderStroke(1.dp, TabBarEdge),
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tabs.forEach { spec ->
                    TabCell(spec, selected = spec.screen == current, onSelect = onSelect)
                }
            }
        }
    }
}

@Composable
private fun RowScope.TabCell(spec: TabSpec, selected: Boolean, onSelect: (AppScreen) -> Unit) {
    val color = if (selected) DarkZenPalette.Accent else DarkZenPalette.TextSecondary
    Box(
        modifier = Modifier
            .weight(1f)
            .then(
                if (selected) {
                    Modifier.background(TabBarCapsule, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onSelect(spec.screen) },
            )
            .semantics { role = Role.Tab }
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                painter = painterResource(spec.icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = spec.label,
                color = color,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}

/** Glass the floating capsule is made of, and the highlight behind the selected tab. */
private val TabBarSurface = Color(0xB31C2029)
private val TabBarEdge = Color(0x14FFFFFF)
private val TabBarCapsule = Color(0xCC3A3D47)

/** Sync when the network comes back (US-09, foreground only in this wave). */
@Composable
private fun AppNetworkSync(onAvailable: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    DisposableEffect(Unit) {
        val manager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE)
            as android.net.ConnectivityManager
        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                onAvailable()
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }
}

/**
 * The auto-lock and sync lifecycle wiring: the monotonic time of the background is
 * captured on stop, and the resume applies the user's timeout (US-08) and syncs (US-09).
 */
@Composable
private fun AppLifecycleEffects(
    sessionStore: SessionStore,
    onResume: () -> Unit,
    owner: androidx.lifecycle.LifecycleOwner,
) {
    val scope = rememberCoroutineScope()
    var backgroundedAt by remember { mutableStateOf<Long?>(null) }
    val observer = remember(owner) {
        LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> backgroundedAt = SystemClock.elapsedRealtime()
                Lifecycle.Event.ON_START -> {
                    val ts = backgroundedAt
                    backgroundedAt = null
                    scope.launch { sessionStore.dispatch(SessionIntent.Resumed(ts)) }
                    onResume()
                }
                else -> {}
            }
        }
    }
    DisposableEffect(owner) {
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun VaultRoutes(
    route: String,
    selectedId: String?,
    vaultListStore: VaultListStore,
    itemDetailStore: ItemDetailStore,
    itemEditStore: ItemEditStore,
    onOpenItem: (String) -> Unit,
    onNewItem: () -> Unit,
    syncMessage: String?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    when (route) {
        "list" -> VaultListScreen(
            store = vaultListStore,
            onOpenItem = onOpenItem,
            onNewItem = onNewItem,
            syncMessage = syncMessage,
        )
        "detail" -> {
            LaunchedEffect(selectedId) { selectedId?.let { itemDetailStore.open(it) } }
            ItemDetailScreen(store = itemDetailStore, onBack = onBack, onEdit = { onNewItem() })
        }
        else -> {
            LaunchedEffect(selectedId) { itemEditStore.begin(selectedId) }
            ItemEditScreen(
                store = itemEditStore,
                folders = vaultListStore.state.value.items
                    .filter { it.type == VaultItemType.FOLDER }
                    .map { it.id to it.title },
                onSaved = onSaved,
                onBack = onBack,
            )
        }
    }
}

private const val SYNC_DEBOUNCE_MILLIS = 2_000L
