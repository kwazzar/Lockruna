@file:Suppress("FunctionNaming")

package com.kwazzar.lockruna.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The system back gesture usually leaves the app, because the screens are switched by
 * state and not by a nav host. Every non-root screen registers this so the gesture
 * moves within the app instead.
 */
@Composable
fun DarkZenBackHandler(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
}

/** The visible "Back" row used above the content of a non-root screen. */
@Composable
fun DarkZenBackRow(modifier: Modifier = Modifier, onBack: () -> Unit) {
    TextButton(
        onClick = onBack,
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Text("Back", color = DarkZenPalette.TextSecondary)
    }
}
