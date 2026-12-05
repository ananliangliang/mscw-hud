package io.github.ananliangliang.mscwhud.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun HudRoute(viewModel: HudViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HudTheme {
        GameHudScreen(state, viewModel::toggleCapture)
    }
}
