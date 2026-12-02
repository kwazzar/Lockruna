@file:Suppress("FunctionNaming", "LongMethod")

package com.kwazzar.lockruna.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.kwazzar.lockruna.presentation.vault.ItemDetailIntent
import com.kwazzar.lockruna.presentation.vault.ItemDetailStore
import kotlinx.coroutines.launch

@Composable
fun ItemDetailScreen(store: ItemDetailStore, onBack: () -> Unit, onEdit: () -> Unit) {
    val state by store.state.collectAsState()
    DarkZenBackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var revealed by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        store.effects.collect { effect ->
            when (effect) {
                is com.kwazzar.lockruna.presentation.vault.ItemDetailEffect.NavigateToEdit -> onEdit()
                com.kwazzar.lockruna.presentation.vault.ItemDetailEffect.Closed -> onBack()
                is com.kwazzar.lockruna.presentation.vault.ItemDetailEffect.SecretRevealed -> {
                    revealed = effect.value
                }
                com.kwazzar.lockruna.presentation.vault.ItemDetailEffect.SecretCopied -> {}
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DarkZenBackRow(onBack = onBack)
        DarkZenPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = state.item?.title ?: "",
                style = DarkZenType.ScreenTitle,
            )
            Text(
                text = state.item?.username ?: "",
                style = DarkZenType.Body,
                color = DarkZenPalette.TextSecondary,
            )
        }
        if (state.secretVisible && revealed != null) {
            DarkZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Secret: $revealed",
                    style = DarkZenType.Body,
                    fontFamily = FontFamily.Monospace,
                    color = DarkZenPalette.TextSecondary,
                )
            }
        }
        DarkZenPrimaryButton(
            onClick = { scope.launch { store.dispatch(ItemDetailIntent.Reveal) } },
        ) {
            Text("Reveal")
        }
        DarkZenSecondaryButton(
            onClick = { scope.launch { store.dispatch(ItemDetailIntent.Hide) } },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Hide")
        }
        DarkZenPrimaryButton(
            onClick = { scope.launch { store.dispatch(ItemDetailIntent.Copy) } },
        ) {
            Text("Copy")
        }
        DarkZenSecondaryButton(
            onClick = { scope.launch { store.dispatch(ItemDetailIntent.Edit) } },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Edit")
        }
        DarkZenDangerButton(
            onClick = { scope.launch { store.dispatch(ItemDetailIntent.DeleteConfirmed) } },
        ) {
            Text("Delete")
        }
    }
}
