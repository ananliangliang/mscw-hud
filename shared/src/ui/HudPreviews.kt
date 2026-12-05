package io.github.ananliangliang.mscwhud.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.github.ananliangliang.mscwhud.data.HudCharacter
import io.github.ananliangliang.mscwhud.data.HudLocation
import io.github.ananliangliang.mscwhud.data.HudReadings
import io.github.ananliangliang.mscwhud.data.HudValue

@Preview(name = "Idle · Narrow", widthDp = 360, heightDp = 580, locale = "en")
@Composable
private fun IdleHudPreview() {
    HudTheme {
        GameHudScreen(HudUiState(), onToggleCapture = {})
    }
}

@Preview(name = "Live · Wide", widthDp = 1280, heightDp = 180, locale = "zh")
@Composable
private fun LiveHudPreview() {
    HudTheme {
        GameHudScreen(
            state = HudUiState(
                readings = HudReadings(
                    hp = HudValue("3,480 / 4,200", 0.83f),
                    mp = HudValue("1,260 / 2,400", 0.525f),
                    exp = HudValue("62.35%", 0.6235f),
                    character = HudCharacter("枫叶旅人", "72", "冰雷法师"),
                    location = HudLocation("维多利亚岛", "魔法密林"),
                ),
                status = CaptureStatus.Updating,
                isSharing = true,
            ),
            onToggleCapture = {},
        )
    }
}
