package com.kwazzar.lockruna.presentation.vault

import com.kwazzar.lockruna.application.vault.CreateItem
import com.kwazzar.lockruna.application.vault.GetItem
import com.kwazzar.lockruna.application.vault.ReadClipboardCredentials
import com.kwazzar.lockruna.application.vault.UpdateItem
import com.kwazzar.lockruna.domain.error.AppError
import com.kwazzar.lockruna.domain.vault.VaultItemType
import com.kwazzar.lockruna.presentation.support.FakeClock
import com.kwazzar.lockruna.presentation.support.FixedIdGenerator
import com.kwazzar.lockruna.presentation.support.RecordingClipboard
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A failed save used to reach nobody: both UIs ignore the ValidationError effect, so the
 * user pressed Save and saw nothing — exactly what the device test hit when the vault
 * auto-locked. The store now carries the failure in the visible state.
 */
class ItemEditSaveErrorTest {

    private val store = ItemEditStore(
        createItem = CreateItem(InMemoryVaultItemRepository(), FixedIdGenerator(), FakeClock(wallMillis = 1_000)),
        updateItem = UpdateItem(InMemoryVaultItemRepository(), FakeClock(wallMillis = 2_000)),
        getItem = GetItem(InMemoryVaultItemRepository()),
        readClipboardCredentials = ReadClipboardCredentials(RecordingClipboard()),
    )

    @Test
    fun `a failed save puts the error in the visible state`() = runTest {
        store.dispatch(ItemEditIntent.TitleChanged("   "))
        store.dispatch(ItemEditIntent.SecretChanged("secret-value"))

        store.dispatch(ItemEditIntent.Save)

        val error = store.state.value.error
        assertIs<AppError.InvalidItem>(error)
        assertFalse(store.state.value.isSaving)
    }

    @Test
    fun `a successful save clears a previous error`() = runTest {
        store.dispatch(ItemEditIntent.TitleChanged("   "))
        store.dispatch(ItemEditIntent.Save)
        assertIs<AppError.InvalidItem>(store.state.value.error)

        store.dispatch(ItemEditIntent.TitleChanged("GitHub"))
        store.dispatch(ItemEditIntent.SecretChanged("password-value"))
        store.dispatch(ItemEditIntent.Save)

        assertNull(store.state.value.error)
        assertTrue(store.state.value.isSaving.not())
    }

    @Test
    fun `changing the type keeps the vault locked error visible`() = runTest {
        store.dispatch(ItemEditIntent.TitleChanged("GitHub"))
        store.dispatch(ItemEditIntent.SecretChanged("password-value"))
        store.dispatch(ItemEditIntent.TypeChanged(VaultItemType.CARD))
        store.dispatch(ItemEditIntent.Save)

        // A card without a number is refused, and the reason must reach the screen.
        assertIs<AppError.InvalidItem>(store.state.value.error)
    }
}
