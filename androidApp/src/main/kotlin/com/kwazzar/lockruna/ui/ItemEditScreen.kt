@file:Suppress("FunctionNaming", "LongMethod", "CyclomaticComplexMethod")

package com.kwazzar.lockruna.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.kwazzar.lockruna.R
import com.kwazzar.lockruna.domain.vault.VaultItemType
import com.kwazzar.lockruna.presentation.vault.ItemEditIntent
import com.kwazzar.lockruna.presentation.vault.ItemEditStore
import kotlinx.coroutines.launch

/**
 * The item form. LOGIN uses username/password/url, CARD a holder and a number,
 * NOTE a body — all on the generic item fields (US-04, US-05).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemEditScreen(
    store: ItemEditStore,
    folders: List<Pair<String, String>>,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val state by store.state.collectAsState()
    val scope = rememberCoroutineScope()
    DarkZenBackHandler(onBack = onBack)
    var title by remember(state.existingId) { mutableStateOf(state.title) }
    var username by remember(state.existingId) { mutableStateOf(state.username) }
    var secret by remember(state.existingId) { mutableStateOf("") }
    var url by remember(state.existingId) { mutableStateOf(state.url) }
    val editing = state.existingId != null

    LaunchedEffect(Unit) {
        store.effects.collect { effect ->
            when (effect) {
                is com.kwazzar.lockruna.presentation.vault.ItemEditEffect.Saved -> onSaved()
                is com.kwazzar.lockruna.presentation.vault.ItemEditEffect.ValidationError -> {}
                is com.kwazzar.lockruna.presentation.vault.ItemEditEffect.ClipboardFilled -> {
                    // Only blank inputs are filled, so a paste never overwrites typed text.
                    if (title.isBlank() && effect.title.isNotEmpty()) {
                        title = effect.title
                        store.dispatch(ItemEditIntent.TitleChanged(effect.title))
                    }
                    if (username.isBlank() && effect.username.isNotEmpty()) {
                        username = effect.username
                        store.dispatch(ItemEditIntent.UsernameChanged(effect.username))
                    }
                    if (secret.isEmpty() && effect.secret.isNotEmpty()) {
                        secret = effect.secret
                        store.dispatch(ItemEditIntent.SecretChanged(effect.secret))
                    }
                    if (url.isBlank() && effect.url.isNotEmpty()) {
                        url = effect.url
                        store.dispatch(ItemEditIntent.UrlChanged(effect.url))
                    }
                }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Edit", style = DarkZenType.ScreenTitle)
            if (state.type == VaultItemType.LOGIN) {
                TextButton(onClick = { scope.launch { store.dispatch(ItemEditIntent.PasteFromClipboard) } }) {
                    Text("Paste", color = DarkZenPalette.Accent)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (!editing) {
            var typeMenuOpen by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = typeMenuOpen,
                onExpandedChange = { typeMenuOpen = it },
            ) {
                DarkZenTextField(
                    value = typeLabel(state.type),
                    onValueChange = {},
                    label = "Type",
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuOpen) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                )
                ExposedDropdownMenu(
                    expanded = typeMenuOpen,
                    onDismissRequest = { typeMenuOpen = false },
                    containerColor = DarkZenPalette.Background,
                ) {
                    listOf(
                        VaultItemType.LOGIN,
                        VaultItemType.CARD,
                        VaultItemType.NOTE,
                        VaultItemType.FOLDER,
                    ).forEach { type ->
                        DropdownMenuItem(
                            text = { Text(typeLabel(type)) },
                            onClick = {
                                typeMenuOpen = false
                                scope.launch { store.dispatch(ItemEditIntent.TypeChanged(type)) }
                            },
                        )
                    }
                }
            }
        }

        DarkZenTextField(
            value = title,
            onValueChange = {
                scope.launch {
                    title = it
                    store.dispatch(ItemEditIntent.TitleChanged(it))
                }
            },
            label = titleLabel(state.type),
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.type != VaultItemType.NOTE) {
            Spacer(Modifier.height(12.dp))
            DarkZenTextField(
                value = username,
                onValueChange = {
                    scope.launch {
                        username = it
                        store.dispatch(ItemEditIntent.UsernameChanged(it))
                    }
                },
                label = usernameLabel(state.type),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        DarkZenTextField(
            value = secret,
            onValueChange = {
                scope.launch {
                    secret = it
                    store.dispatch(ItemEditIntent.SecretChanged(it))
                }
            },
            label = secretLabel(state.type),
            visualTransformation = if (state.type == VaultItemType.NOTE) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.type == VaultItemType.LOGIN) {
            Spacer(Modifier.height(12.dp))
            DarkZenTextField(
                value = url,
                onValueChange = {
                    scope.launch {
                        url = it
                        store.dispatch(ItemEditIntent.UrlChanged(it))
                    }
                },
                label = "URL",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))
        Text("Folder", style = DarkZenType.SectionTitle)
        if (folders.isEmpty()) {
            Text(
                text = "No folder",
                style = DarkZenType.Caption,
                color = DarkZenPalette.TextSecondary,
            )
        }
        folders.forEach { (folderId, folderName) ->
            val selected = state.folderId == folderId
            DarkZenCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { scope.launch { store.dispatch(ItemEditIntent.FolderSelected(folderId)) } },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = DarkZenPalette.Accent,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    Text(
                        text = folderName,
                        style = DarkZenType.Body,
                        color = if (selected) DarkZenPalette.Accent else DarkZenPalette.TextPrimary,
                    )
                }
            }
        }
        if (state.folderId != null) {
            DarkZenCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { scope.launch { store.dispatch(ItemEditIntent.FolderSelected(null)) } },
            ) {
                Text(
                    text = "No folder",
                    style = DarkZenType.Body,
                    color = DarkZenPalette.TextSecondary,
                )
            }
        }

        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(saveFailedMessage(error), color = DarkZenPalette.Danger)
        }
        Spacer(Modifier.height(12.dp))
        DarkZenPrimaryButton(
            onClick = { scope.launch { store.dispatch(ItemEditIntent.Save) } },
        ) {
            Text("Save")
        }
        Spacer(Modifier.height(12.dp))
        DarkZenSecondaryButton(onClick = onBack) {
            Text("Back")
        }
    }
}

private fun typeLabel(type: VaultItemType): String = when (type) {
    VaultItemType.LOGIN -> "Login"
    VaultItemType.CARD -> "Card"
    VaultItemType.NOTE -> "Note"
    VaultItemType.FOLDER -> "Folder"
}

private fun titleLabel(type: VaultItemType): String = when (type) {
    VaultItemType.CARD -> "Card name"
    else -> "Title"
}

private fun usernameLabel(type: VaultItemType): String = when (type) {
    VaultItemType.CARD -> "Card holder"
    else -> "Username"
}

private fun secretLabel(type: VaultItemType): String = when (type) {
    VaultItemType.CARD -> "Card number"
    VaultItemType.NOTE -> "Note"
    else -> "Password"
}

/** Why the save failed, in words a user can act on. */
@Composable
private fun saveFailedMessage(error: com.kwazzar.lockruna.domain.error.AppError): String = when (error) {
    is com.kwazzar.lockruna.domain.error.AppError.VaultLocked ->
        "The vault is locked. Unlock it and save again."
    is com.kwazzar.lockruna.domain.error.AppError.ClipboardEmpty ->
        "Nothing to paste. Copy a login or password first."
    else -> "Save failed. Check the fields."
}
