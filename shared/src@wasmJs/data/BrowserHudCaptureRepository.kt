@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.ananliangliang.mscwhud.data

import kotlinx.browser.document
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.job
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLMediaElement
import org.w3c.dom.HTMLVideoElement
import org.w3c.dom.mediacapture.MediaStream
import org.w3c.dom.mediacapture.MediaTrackConstraints
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.js.JsAny
import kotlin.js.JsException
import kotlin.js.Promise
import kotlin.js.asJsException
import kotlin.js.toList
import kotlin.js.unsafeCast

private external interface BrowserError : JsAny {
    val name: String?
}

internal class BrowserHudCaptureRepository : HudCaptureRepository {
    override fun capture(): Flow<HudCaptureEvent> = flow {
        val video = document.createElement("video").unsafeCast<HTMLVideoElement>().apply {
            muted = true
            playsInline = true
        }
        // Call directly from the button's coroutine to retain the browser's user activation.
        val stream = try {
            val request = chooseWindow()
            // The picker owns its lifetime. If cancelled while it is open, release any stream it returns.
            withContext(NonCancellable) { request.awaitBrowserResult() }
        } catch (failure: JsException) {
            val name = failure.thrownValue?.unsafeCast<BrowserError>()?.name
            if (name != "NotAllowedError" && name != "AbortError") throw failure
            currentCoroutineContext().ensureActive()
            emit(HudCaptureEvent.PermissionDenied)
            return@flow
        }

        val tracks = stream.getTracks().toList()
        try {
            coroutineScope {
                val track = checkNotNull(stream.getVideoTracks().toList().firstOrNull())
                val captureJob = currentCoroutineContext().job
                track.addEventListener("ended", { captureJob.cancel(WindowSharingEnded()) })
                currentCoroutineContext().ensureActive()
                emit(HudCaptureEvent.Loading)
                video.srcObject = stream
                val hasFrame = withTimeoutOrNull(5_000) {
                    video.play().awaitBrowserResult()
                    while (video.readyState < HTMLMediaElement.HAVE_CURRENT_DATA || video.videoWidth == 0) delay(16)
                    true
                }
                check(hasFrame == true)
                // Ask for the original window resolution so OCR can see small HUD text.
                try {
                    withTimeoutOrNull(600) { track.applyConstraints(largerFrameConstraints()).awaitBrowserResult() }
                } catch (_: JsException) {
                    // Continue at the negotiated resolution.
                }

                prepareHudOcr().awaitBrowserResult()
                emit(HudCaptureEvent.Recognizing)
                val statCanvas = document.createElement("canvas").unsafeCast<HTMLCanvasElement>()
                val characterCanvas = document.createElement("canvas").unsafeCast<HTMLCanvasElement>()
                val miniMapCanvas = document.createElement("canvas").unsafeCast<HTMLCanvasElement>()
                while (true) {
                    if (video.readyState >= HTMLMediaElement.HAVE_CURRENT_DATA && video.videoWidth > 0 && video.videoHeight > 0) {
                        val result = recognizeHud(video, statCanvas, characterCanvas, miniMapCanvas).awaitBrowserResult()
                        val readings = HudReadings(
                            hp = result.hp?.toHudValue(),
                            mp = result.mp?.toHudValue(),
                            exp = result.exp?.toHudValue(),
                            character = with(result.character) { HudCharacter(name, level, job) },
                            location = result.location?.let { HudLocation(it.road, it.title) },
                        )
                        emit(HudCaptureEvent.Readings(readings))
                    }
                    delay(500)
                }
            }
        } catch (_: WindowSharingEnded) {
            currentCoroutineContext().ensureActive()
            emit(HudCaptureEvent.Ended)
        } finally {
            tracks.forEach { it.stop() }
            video.srcObject = null
        }
    }
}

private class WindowSharingEnded : CancellationException()

private fun OcrHudValue.toHudValue() = HudValue(text, fraction.toFloat(), detail)

private fun chooseWindow(): Promise<MediaStream> =
    js("navigator.mediaDevices.getDisplayMedia({ video: { displaySurface: 'window' }, audio: false, selfBrowserSurface: 'exclude' })")

private fun largerFrameConstraints(): MediaTrackConstraints =
    js("({ width: { ideal: 3840 }, height: { ideal: 2160 }, resizeMode: 'none' })")

private suspend fun <T : JsAny?> Promise<T>.awaitBrowserResult(): T =
    suspendCancellableCoroutine { continuation ->
        then(
            onFulfilled = { value ->
                continuation.resume(value)
                null
            },
            onRejected = { error ->
                continuation.resumeWithException(error.asJsException())
                null
            },
        )
    }
