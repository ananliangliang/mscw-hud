package io.github.ananliangliang.mscwhud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.ananliangliang.mscwhud.data.BrowserHudCaptureRepository
import io.github.ananliangliang.mscwhud.resources.Res
import io.github.ananliangliang.mscwhud.resources.app_language_tag
import io.github.ananliangliang.mscwhud.resources.app_name
import io.github.ananliangliang.mscwhud.ui.HudRoute
import io.github.ananliangliang.mscwhud.ui.HudViewModel
import kotlinx.browser.document
import org.jetbrains.compose.resources.stringResource

@Composable
fun App() {
    val appName = stringResource(Res.string.app_name)
    val languageTag = stringResource(Res.string.app_language_tag)
    SideEffect {
        if (appName.isNotEmpty()) document.title = appName
        if (languageTag.isNotEmpty()) document.documentElement?.setAttribute("lang", languageTag)
    }
    val hudViewModel = viewModel { HudViewModel(BrowserHudCaptureRepository()) }
    HudRoute(hudViewModel)
}
