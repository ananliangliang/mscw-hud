import { drawCharacterStrip, drawHudStrip, drawMiniMapTitles } from "./hud-frame.mjs";

const sdkUrl = "https://cdn.jsdelivr.net/npm/@paddleocr/paddleocr-js@0.4.2/+esm";
const ortAssets = "https://cdn.jsdelivr.net/npm/onnxruntime-web@1.26.0/dist/";
const formatNumber = new Intl.NumberFormat("en-US");

let engine;
let pendingPrediction = Promise.resolve();

export function prepareHudOcr() {
    engine ??= import(sdkUrl).then(async ({ PaddleOCR }) => {
        const ocr = await PaddleOCR.create({
            initialize: false,
            textDetectionModelName: "PP-OCRv6_tiny_det",
            textRecognitionModelName: "PP-OCRv6_tiny_rec",
            // The SDK tries WebGPU first and falls back to WASM for each model.
            ortOptions: { backend: "auto", numThreads: 1, wasmPaths: ortAssets },
        });
        try {
            await ocr.initialize();
            return ocr;
        } catch (error) {
            await ocr.dispose();
            throw error;
        }
    }).catch(error => {
        engine = undefined;
        throw error;
    });
    return engine;
}

export function recognizeHud(video, statCanvas, characterCanvas, miniMapCanvas) {
    const prediction = pendingPrediction.then(async () => {
        const ocr = await prepareHudOcr();
        const { videoWidth: width, videoHeight: height } = video;
        drawHudStrip(video, width, height, statCanvas);
        drawCharacterStrip(video, width, height, characterCanvas);
        drawMiniMapTitles(video, width, height, miniMapCanvas);
        const [stats, character, miniMap] = await ocr.predict([statCanvas, characterCanvas, miniMapCanvas], {
            textDetLimitType: "max",
            textDetLimitSideLen: 960,
        });
        return {
            ...readHud(stats.items, statCanvas.width),
            character: readCharacter(character.items, characterCanvas.width, characterCanvas.height),
            location: readLocation(miniMap.items, miniMapCanvas.width, miniMapCanvas.height),
        };
    });
    pendingPrediction = prediction.catch(() => {});
    return prediction;
}

export function readHud(items, width) {
    // MapleStory Classic World places HP, MP and EXP side by side in the bottom strip.
    const fields = [[], [], []];
    for (const { poly, text, score } of items) {
        if (score < 0.45) continue;
        const left = Math.min(...poly.map(([x]) => x));
        const position = left / width;
        const column = position < 0.23 ? 0 : position < 0.55 ? 1 : 2;
        fields[column].push({ left, text });
    }
    const [hpText, mpText, expText] = fields.map(field => field
        .sort((a, b) => a.left - b.left)
        .map(({ text }) => text)
        .join("")
        .normalize("NFKC")
        .replace(/[,，\s]/g, ""));
    return { hp: readGauge(hpText), mp: readGauge(mpText), exp: readExperience(expText) };
}

export function readCharacter(items, width, height) {
    const boxes = textBoxes(items);
    const levelText = joinText(boxes.filter(box => box.left < width * 0.36));
    const level = levelText.match(/(?:^|\bLV\.?\s*)(\d{1,3})\b/i)?.[1];
    const identity = boxes.filter(box => box.left >= width * 0.36);
    const job = joinText(identity.filter(box => box.centerY < height * 0.51));
    const name = joinText(identity.filter(box => box.centerY >= height * 0.51));
    return {
        level: level && Number(level) > 0 ? level : null,
        job: /\p{L}/u.test(job) ? job : null,
        name: /^[\p{L}\p{N}]+$/u.test(name) ? name : null,
    };
}

export function readLocation(items, width, height) {
    const boxes = textBoxes(items).sort((a, b) => a.centerY - b.centerY);
    const header = boxes.find(box => /^mini\s*map$/i.test(box.text));
    const rows = [];
    for (const box of boxes) {
        if (box.left < width * 0.035) continue;
        if (header && box.centerY <= header.centerY + header.height) continue;
        if (/^(mini\s*map|world)$/i.test(box.text)) continue;
        const row = rows.at(-1);
        if (row && box.centerY - row[0].centerY < Math.min(box.height, row[0].height) * 0.6) {
            row.push(box);
        } else {
            rows.push([box]);
        }
    }

    const lines = [];
    for (const row of rows) {
        row.sort((a, b) => a.left - b.left);
        const first = row[0];
        if (first.left > width * 0.52) continue;
        if (header && first.centerY - header.centerY > height * 0.48) continue;

        // Keep OCR fragments of the same title and ignore separate labels farther to the right.
        const words = [first];
        for (const word of row.slice(1)) {
            const previous = words.at(-1);
            if (word.left - previous.right > Math.max(word.height, previous.height) * 1.5) break;
            words.push(word);
        }
        const text = joinText(words);
        if (/\p{L}{2}/u.test(text)) lines.push({ ...first, text });
    }

    for (let index = 1; index < lines.length; index++) {
        const road = lines[index - 1];
        const map = lines[index];
        const lineHeight = Math.max(road.height, map.height);
        const separation = map.centerY - road.centerY;
        if (Math.abs(road.left - map.left) <= lineHeight * 0.8 &&
            separation >= Math.min(road.height, map.height) * 0.8 &&
            separation <= lineHeight * 2.8) {
            return { road: road.text, title: map.text };
        }
    }

    // A single readable line can be shown on its own without assigning it to a road or map.
    return lines.length === 1 && (header || lines[0].score >= 0.65)
        ? { road: null, title: lines[0].text }
        : null;
}

function textBoxes(items) {
    return items.filter(({ score }) => score >= 0.45).map(({ poly, text, score }) => {
        const xs = poly.map(([x]) => x);
        const ys = poly.map(([, y]) => y);
        const top = Math.min(...ys);
        const bottom = Math.max(...ys);
        return {
            left: Math.min(...xs),
            right: Math.max(...xs),
            centerY: (top + bottom) / 2,
            height: bottom - top,
            text: text.normalize("NFKC").trim(),
            score,
        };
    });
}

function joinText(boxes) {
    return boxes.sort((a, b) => a.left - b.left).map(({ text }) => text).join(" ").trim();
}

function readGauge(text) {
    const match = text.match(/(\d+)\s*\/\s*(\d+)/);
    if (!match) return null;
    const current = Number(match[1]);
    const max = Number(match[2]);
    if (!Number.isSafeInteger(max) || max <= 0 || current > max) return null;
    return { text: `${formatNumber.format(current)} / ${formatNumber.format(max)}`, fraction: current / max };
}

function readExperience(text) {
    // The HUD puts the percentage in brackets after the current EXP. OCR can drop the percent sign.
    const match = text.match(/(^|[^\d.])(\d{1,3}(?:\.\d+)?)%/)
        ?? text.match(/(\[)(\d{1,3}(?:\.\d+)?)\]$/);
    if (!match) return null;
    const [, separator, percentText] = match;
    const percent = Number(percentText);
    if (percent > 100) return null;

    // OCR can mistake the thousands comma in the current EXP for a dot.
    const current = separator === "[" || separator === "|"
        ? text.slice(0, match.index).match(/(?:^|[^\d.])(\d{1,3}(?:\.\d{3})+|\d+)$/)?.[1]
        : undefined;
    const percentage = `${percent.toFixed(2)}%`;
    const detail = current ? formatNumber.format(BigInt(current.replace(/\./g, ""))) : null;
    return { text: percentage, fraction: percent / 100, detail };
}
