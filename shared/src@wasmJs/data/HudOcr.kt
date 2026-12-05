@file:OptIn(ExperimentalWasmJsInterop::class)
@file:JsModule("./hud-ocr.mjs")

package io.github.ananliangliang.mscwhud.data

import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLVideoElement
import kotlin.js.JsAny
import kotlin.js.Promise

internal external interface OcrHudValue : JsAny {
    val text: String
    val fraction: Double
    val detail: String?
}

internal external interface OcrHudCharacter : JsAny {
    val name: String?
    val level: String?
    val job: String?
}

internal external interface OcrHudLocation : JsAny {
    val road: String?
    val title: String
}

internal external interface OcrHudReadings : JsAny {
    val hp: OcrHudValue?
    val mp: OcrHudValue?
    val exp: OcrHudValue?
    val character: OcrHudCharacter
    val location: OcrHudLocation?
}

internal external fun prepareHudOcr(): Promise<JsAny>
internal external fun recognizeHud(
    video: HTMLVideoElement,
    statCanvas: HTMLCanvasElement,
    characterCanvas: HTMLCanvasElement,
    miniMapCanvas: HTMLCanvasElement,
): Promise<OcrHudReadings>
