@file:Suppress("FunctionNaming", "LongMethod")

package com.kwazzar.lockruna.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.kwazzar.lockruna.R
import com.kwazzar.lockruna.domain.session.AutoLockPolicy
import com.kwazzar.lockruna.presentation.vault.DevicesIntent
import com.kwazzar.lockruna.presentation.vault.DevicesStore
import com.kwazzar.lockruna.presentation.vault.SettingsEffect
import com.kwazzar.lockruna.presentation.vault.SettingsIntent
import com.kwazzar.lockruna.presentation.vault.SettingsStore
import kotlinx.coroutines.launch

/** The devices of the account, with revocation (US-10). */
@Composable
fun DevicesScreen(store: DevicesStore, onBack: () -> Unit) {
    val state by store.state.collectAsState()
    val scope = rememberCoroutineScope()
    DarkZenBackHandler(onBack = onBack)
    var revoking by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { store.dispatch(DevicesIntent.Load) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Devices",
            style = DarkZenType.SectionTitle,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        if (state.isLoading) {
            CircularProgressIndicator(color = DarkZenPalette.Accent)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.devices) { device ->
                    DarkZenCard(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = device.name,
                                    style = DarkZenType.Body,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = device.platform,
                                        style = DarkZenType.Caption,
                                        color = DarkZenPalette.TextSecondary,
                                    )
                                    if (device.current) {
                                        Text(
                                            text = "This device",
                                            style = DarkZenType.Caption,
                                            color = DarkZenPalette.TextSecondary,
                                        )
                                    }
                                }
                            }
                            if (!device.current) {
                                TextButton(
                                    onClick = { revoking = device.id },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = DarkZenPalette.Danger,
                                    ),
                                ) { Text("Revoke") }
                            }
                        }
                    }
                }
            }
        }
        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            DarkZenCard(modifier = Modifier.fillMaxWidth()) {
                Text("Could not load the devices", color = DarkZenPalette.Danger)
            }
        }
    }

    val pending = revoking
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { revoking = null },
            containerColor = DarkZenPalette.Background,
            title = { Text("Revoke this device?", color = DarkZenPalette.TextPrimary) },
            text = {
                Text(
                    "Its tokens stop working right away.",
                    color = DarkZenPalette.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        revoking = null
                        scope.launch { store.dispatch(DevicesIntent.Revoke(pending)) }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DarkZenPalette.Danger),
                ) { Text("Revoke") }
            },
            dismissButton = {
                TextButton(
                    onClick = { revoking = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = DarkZenPalette.TextSecondary),
                ) { Text("Cancel") }
            },
        )
    }
}

/** Auto-lock timeout (US-08), biometric unlock (US-07) and account deletion (US-11). */
@Composable
fun SettingsScreen(store: SettingsStore, onAccountDeleted: () -> Unit, onBack: () -> Unit, onLockNow: () -> Unit) {
    val state by store.state.collectAsState()
    val scope = rememberCoroutineScope()
    DarkZenBackHandler(onBack = onBack)
    var deletionPassword by remember { mutableStateOf("") }
    var showDeleteForm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { store.dispatch(SettingsIntent.Load) }
    LaunchedEffect(Unit) {
        store.effects.collect { effect ->
            if (effect is SettingsEffect.AccountDeleted) {
                deletionPassword = ""
                showDeleteForm = false
                onAccountDeleted()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Lock now
        DarkZenPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.clickable { onLockNow() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Lock now", color = DarkZenPalette.TextPrimary, style = DarkZenType.SectionTitle)
                Spacer(Modifier.weight(1f))
                androidx.compose.material3.Icon(
                    painter = painterResource(R.drawable.ic_tab_lock),
                    contentDescription = null,
                    tint = DarkZenPalette.Accent,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        DarkZenPanel {
            Text("Auto-lock", style = DarkZenType.SectionTitle)
            Spacer(Modifier.height(8.dp))
            state.choices.forEach { policy ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = autoLockLabel(policy),
                        color = DarkZenPalette.TextPrimary,
                        style = DarkZenType.Body,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { scope.launch { store.dispatch(SettingsIntent.PolicyChanged(policy)) } },
                    )
                    if (state.policy == policy) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = DarkZenPalette.Accent,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }

        DarkZenPanel {
            Text("Biometric unlock", style = DarkZenType.SectionTitle)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Unlock with biometrics",
                    color = if (state.biometricsAvailable) DarkZenPalette.TextPrimary else DarkZenPalette.TextSecondary,
                    style = DarkZenType.Body,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.biometricsEnabled,
                    enabled = state.biometricsAvailable,
                    onCheckedChange = { enabled ->
                        scope.launch { store.dispatch(SettingsIntent.BiometricsToggled(enabled)) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkZenPalette.TextPrimary,
                        checkedTrackColor = DarkZenPalette.Accent,
                        checkedBorderColor = DarkZenPalette.Accent,
                        uncheckedThumbColor = DarkZenPalette.TextSecondary,
                        uncheckedTrackColor = DarkZenPalette.Panel,
                        uncheckedBorderColor = DarkZenPalette.TextSecondary,
                    ),
                )
            }
            if (!state.biometricsAvailable) {
                Text(
                    "Not available on this device",
                    color = DarkZenPalette.TextSecondary,
                    style = DarkZenType.Caption,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        DarkZenPanel {
            Text("Delete account", style = DarkZenType.SectionTitle)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The account and every record are erased. This cannot be undone.",
                color = DarkZenPalette.TextSecondary,
                style = DarkZenType.Caption,
            )
            if (showDeleteForm) {
                Spacer(Modifier.height(12.dp))
                DarkZenTextField(
                    value = deletionPassword,
                    onValueChange = { deletionPassword = it },
                    label = "Master password",
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (state.error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Something went wrong", color = DarkZenPalette.Danger)
                }
                TextButton(
                    onClick = {
                        val password = deletionPassword
                        deletionPassword = ""
                        showDeleteForm = false
                        scope.launch {
                            store.dispatch(SettingsIntent.DeletionPasswordChanged(password))
                            store.dispatch(SettingsIntent.DeleteAccount)
                        }
                    },
                    enabled = deletionPassword.isNotEmpty(),
                    colors = ButtonDefaults.textButtonColors(contentColor = DarkZenPalette.Danger),
                ) { Text("Delete forever") }
            } else {
                Spacer(Modifier.height(12.dp))
                DarkZenDangerButton(onClick = { showDeleteForm = true }) { Text("Delete account") }
            }
        }
    }
}

private fun autoLockLabel(policy: AutoLockPolicy): String = when (policy.timeoutMillis) {
    AutoLockPolicy.IMMEDIATE_MILLIS -> "Immediately"
    AutoLockPolicy.ONE_MINUTE_MILLIS -> "After 1 minute"
    AutoLockPolicy.FIVE_MINUTES_MILLIS -> "After 5 minutes"
    AutoLockPolicy.FIFTEEN_MINUTES_MILLIS -> "After 15 minutes"
    else -> "After ${policy.timeoutMillis / MILLIS_PER_SECOND} seconds"
}

private const val MILLIS_PER_SECOND = 1_000L
