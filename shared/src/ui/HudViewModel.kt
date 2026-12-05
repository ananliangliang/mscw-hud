package io.github.ananliangliang.mscwhud.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ananliangliang.mscwhud.data.HudCaptureEvent
import io.github.ananliangliang.mscwhud.data.HudCaptureRepository
import io.github.ananliangliang.mscwhud.data.HudReadings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class CaptureStatus {
    Idle, Selecting, Loading, Recognizing, Updating, NoReadings, Stopped, Ended,
    PermissionDenied, ShareFailed, OcrFailed, RecognitionInterrupted,
}

internal data class HudUiState(
    val readings: HudReadings = HudReadings(),
    val status: CaptureStatus = CaptureStatus.Idle,
    val isSharing: Boolean = false,
    val canToggleCapture: Boolean = true,
)

internal class HudViewModel(
    private val repository: HudCaptureRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(HudUiState())
    val uiState = mutableState.asStateFlow()
    private var session: Job? = null

    fun toggleCapture() {
        if (!uiState.value.canToggleCapture) return

        val running = session
        if (running != null) {
            mutableState.update {
                it.copy(status = CaptureStatus.Stopped, isSharing = false, canToggleCapture = false)
            }
            running.cancel()
            return
        }

        mutableState.value = HudUiState(status = CaptureStatus.Selecting, canToggleCapture = false)
        // The browser requires getDisplayMedia to start in the button's user activation.
        val launched = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                repository.capture().collect { onCaptureEvent(it) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.update {
                    val failure = when (it.status) {
                        CaptureStatus.Selecting -> CaptureStatus.ShareFailed
                        CaptureStatus.Loading -> CaptureStatus.OcrFailed
                        else -> CaptureStatus.RecognitionInterrupted
                    }
                    it.copy(status = failure)
                }
            } finally {
                session = null
                mutableState.update { it.copy(isSharing = false, canToggleCapture = true) }
            }
        }
        session = launched.takeUnless { it.isCompleted }
    }

    private fun onCaptureEvent(event: HudCaptureEvent) {
        mutableState.update { state ->
            when (event) {
                HudCaptureEvent.Loading ->
                    state.copy(status = CaptureStatus.Loading, isSharing = true, canToggleCapture = true)
                HudCaptureEvent.Recognizing -> state.copy(status = CaptureStatus.Recognizing)
                HudCaptureEvent.PermissionDenied -> state.copy(status = CaptureStatus.PermissionDenied)
                HudCaptureEvent.Ended -> state.copy(status = CaptureStatus.Ended)
                is HudCaptureEvent.Readings -> {
                    val frame = event.value
                    if (frame == HudReadings()) {
                        state.copy(readings = frame, status = CaptureStatus.NoReadings)
                    } else {
                        state.copy(readings = frame.withFallback(state.readings), status = CaptureStatus.Updating)
                    }
                }
            }
        }
    }
}
