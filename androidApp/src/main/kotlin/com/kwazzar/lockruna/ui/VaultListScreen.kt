@file:Suppress("FunctionNaming", "LongMethod")

package com.kwazzar.lockruna.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kwazzar.lockruna.presentation.vault.ItemUi
import com.kwazzar.lockruna.presentation.vault.VaultListIntent
import com.kwazzar.lockruna.presentation.vault.VaultListStore
import kotlinx.coroutines.launch

@Composable
fun VaultListScreen(store: VaultListStore, onOpenItem: (String) -> Unit, onNewItem: () -> Unit, syncMessage: String?) {
    val state by store.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        store.effects.collect { effect ->
            when (effect) {
                is com.kwazzar.lockruna.presentation.vault.VaultListEffect.OpenItem -> onOpenItem(effect.id)
                is com.kwazzar.lockruna.presentation.vault.VaultListEffect.SecretRevealed -> {}
                com.kwazzar.lockruna.presentation.vault.VaultListEffect.SecretCopied -> {}
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(top = 8.dp),
    ) {
        Text(
            text = "Vault",
            style = DarkZenType.ScreenTitle,
            modifier = Modifier.padding(start = 16.dp, bottom = 12.dp),
        )
        DarkZenTextField(
            value = state.searchQuery ?: "",
            onValueChange = { scope.launch { store.dispatch(VaultListIntent.Search(it)) } },
            label = "Search",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
        )
        if (syncMessage != null) {
            Text(
                text = syncMessage,
                style = DarkZenType.Caption,
                color = DarkZenPalette.TextSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
        ) {
            items(state.items) { item -> ItemRow(item, store) }
        }
        DarkZenPrimaryButton(
            onClick = onNewItem,
            modifier = Modifier.padding(14.dp),
        ) {
            Text("New item")
        }
    }
}

@Composable
private fun ItemRow(item: ItemUi, store: VaultListStore) {
    val scope = rememberCoroutineScope()
    DarkZenCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clickable(role = Role.Button) {
                scope.launch { store.dispatch(VaultListIntent.ItemClicked(item.id)) }
            },
    ) {
        Text(
            text = item.title,
            style = DarkZenType.Body,
            fontWeight = FontWeight.SemiBold,
        )
        val username = item.username
        if (username != null) {
            Text(
                text = username,
                style = DarkZenType.Caption,
                color = DarkZenPalette.TextSecondary,
            )
        }
    }
}
