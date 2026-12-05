package io.github.ananliangliang.mscwhud.data

import kotlinx.coroutines.flow.Flow

internal interface HudCaptureRepository {
    fun capture(): Flow<HudCaptureEvent>
}

internal sealed interface HudCaptureEvent {
    data object Loading : HudCaptureEvent
    data object Recognizing : HudCaptureEvent
    data class Readings(val value: HudReadings) : HudCaptureEvent
    data object PermissionDenied : HudCaptureEvent
    data object Ended : HudCaptureEvent
}
