package io.github.ananliangliang.mscwhud.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ananliangliang.mscwhud.resources.Res
import io.github.ananliangliang.mscwhud.resources.capture_cancelled
import io.github.ananliangliang.mscwhud.resources.capture_choosing
import io.github.ananliangliang.mscwhud.resources.capture_ended
import io.github.ananliangliang.mscwhud.resources.capture_live
import io.github.ananliangliang.mscwhud.resources.capture_no_readings
import io.github.ananliangliang.mscwhud.resources.capture_ocr_failed
import io.github.ananliangliang.mscwhud.resources.capture_recognition_interrupted
import io.github.ananliangliang.mscwhud.resources.capture_select_window
import io.github.ananliangliang.mscwhud.resources.capture_share_failed
import io.github.ananliangliang.mscwhud.resources.capture_stop_sharing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LiveHudCapture(state: HudUiState, onToggleCapture: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(
        when {
            state.status == CaptureStatus.Selecting -> Res.string.capture_choosing
            state.isSharing -> Res.string.capture_stop_sharing
            else -> Res.string.capture_select_window
        },
    )
    val colorScheme = MaterialTheme.colorScheme
    val liveColor = LocalHudColors.current.live
    val playingColor = colorScheme.onSurface
    val iconColor = if (state.canToggleCapture) playingColor else playingColor.copy(alpha = 0.45f)

    Box(modifier.size(width = 48.dp, height = 61.dp)) {
        IconButton(
            onClick = onToggleCapture,
            enabled = state.canToggleCapture,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(48.dp)
                .semantics { contentDescription = label },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = colorScheme.surfaceContainerHigh,
                disabledContainerColor = colorScheme.surfaceContainerHigh,
            ),
        ) {
            if (state.status == CaptureStatus.Selecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = playingColor,
                    strokeWidth = 2.dp,
                )
            } else {
                Canvas(Modifier.size(18.dp)) {
                    if (state.isSharing) {
                        drawRoundRect(liveColor, cornerRadius = CornerRadius(2.dp.toPx()))
                    } else {
                        val play = Path().apply {
                            moveTo(size.width * 0.2f, 0f)
                            lineTo(size.width, size.height / 2f)
                            lineTo(size.width * 0.2f, size.height)
                            close()
                        }
                        drawPath(play, iconColor)
                    }
                }
            }
        }
        if (state.isSharing) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).background(liveColor, CircleShape))
                Text(
                    stringResource(Res.string.capture_live),
                    color = liveColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
internal fun CaptureFeedback(status: CaptureStatus) {
    val message = when (status) {
        CaptureStatus.NoReadings -> Res.string.capture_no_readings
        CaptureStatus.Ended -> Res.string.capture_ended
        CaptureStatus.PermissionDenied -> Res.string.capture_cancelled
        CaptureStatus.ShareFailed -> Res.string.capture_share_failed
        CaptureStatus.OcrFailed -> Res.string.capture_ocr_failed
        CaptureStatus.RecognitionInterrupted -> Res.string.capture_recognition_interrupted
        else -> return
    }
    Text(
        stringResource(message),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
