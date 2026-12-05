package io.github.ananliangliang.mscwhud.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.ananliangliang.mscwhud.resources.Res
import io.github.ananliangliang.mscwhud.resources.character_level
import io.github.ananliangliang.mscwhud.resources.location_on
import io.github.ananliangliang.mscwhud.resources.reading_unavailable
import io.github.ananliangliang.mscwhud.data.HudReadings
import io.github.ananliangliang.mscwhud.data.HudValue
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val cardShape = RoundedCornerShape(14.dp)
private val cardWidth = 278.dp
private val cardHeight = 126.dp
private val cardGap = 12.dp

@Composable
internal fun GameHudScreen(state: HudUiState, onToggleCapture: () -> Unit) {
    val readings = state.readings.takeIf { state.isSharing }
    val hudColors = LocalHudColors.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        val columns = when {
            maxWidth >= 1600.dp -> 5
            maxWidth >= 1200.dp -> 4
            maxWidth >= 840.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }
        BoxWithConstraints(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                .widthIn(max = cardWidth * columns + cardGap * (columns - 1)),
        ) {
            val width = with(LocalDensity.current) {
                val rowWidth = constraints.maxWidth - cardGap.roundToPx() * (columns - 1)
                minOf(cardWidth, (rowWidth / columns).toDp())
            }
            val card = Modifier.size(width, cardHeight)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(cardGap),
                    verticalArrangement = Arrangement.spacedBy(cardGap),
                    maxItemsInEachRow = columns,
                ) {
                    CharacterCard(state, readings, onToggleCapture, card)
                    StatCard("HP", readings?.hp, hudColors.hp, card)
                    StatCard("MP", readings?.mp, hudColors.mp, card)
                    StatCard("EXP", readings?.exp, hudColors.exp, card)
                }
                CaptureFeedback(state.status)
            }
        }
    }
}

@Composable
private fun Modifier.cardSurface() = background(MaterialTheme.colorScheme.surfaceContainer, cardShape)
    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
    .padding(horizontal = 14.dp, vertical = 12.dp)

@Composable
private fun CharacterCard(
    state: HudUiState,
    readings: HudReadings?,
    onToggleCapture: () -> Unit,
    modifier: Modifier,
) {
    val unavailable = stringResource(Res.string.reading_unavailable)
    val character = readings?.character
    val location = readings?.location
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val hudColors = LocalHudColors.current
    Box(modifier.cardSurface()) {
        Column(Modifier.fillMaxWidth().padding(end = 51.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    character?.name ?: unavailable,
                    modifier = Modifier.weight(1f, fill = false),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                character?.level?.let { level ->
                    Text(
                        stringResource(Res.string.character_level, level),
                        modifier = Modifier
                            .background(hudColors.levelBackground, RoundedCornerShape(5.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        color = hudColors.onLevelBackground,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
            if (character?.job != null) {
                Text(
                    character.job,
                    color = secondary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        LiveHudCapture(state, onToggleCapture, Modifier.align(Alignment.TopEnd))
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.location_on),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = secondary,
            )
            Column {
                location?.road?.let { road ->
                    Text(
                        road,
                        color = secondary,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    location?.title ?: unavailable,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: HudValue?, color: Color, modifier: Modifier) {
    val fraction = value?.fraction ?: 0f
    Column(
        modifier = modifier.cardSurface().semantics(mergeDescendants = true) {
            progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
        },
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val style = MaterialTheme.typography.labelLarge
            val secondary = MaterialTheme.colorScheme.onSurfaceVariant
            Text(label, color = secondary, fontWeight = FontWeight.SemiBold, style = style)
            value?.detail?.let { detail ->
                Text(detail, color = secondary, style = style.copy(fontFeatureSettings = "tnum"), maxLines = 1)
            }
        }
        Text(
            value?.text ?: stringResource(Res.string.reading_unavailable),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(LocalHudColors.current.progressTrack, CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color, CircleShape),
            )
        }
    }
}
