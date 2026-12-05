// The Classic World character panel and gauges share a bottom-aligned strip.
export function drawHudStrip(source, width, height, canvas) {
    const cropHeight = Math.min(height, width * 0.028);
    drawCrop(source, canvas, width * 0.365, height - cropHeight, width * 0.266, cropHeight, 864);
}

export function drawCharacterStrip(source, width, height, canvas) {
    const cropHeight = Math.min(height, width * 0.028);
    drawCrop(source, canvas, width * 0.207, height - cropHeight, width * 0.158, cropHeight, 512);
}

export function drawMiniMapTitles(source, width, height, canvas) {
    // Include the header as an anchor and allow for smaller capture windows and window chrome.
    const cropWidth = Math.min(width, Math.max(380, width * 0.18));
    const cropHeight = Math.min(height, Math.max(180, width * 0.088));
    drawCrop(source, canvas, 0, 0, cropWidth, cropHeight, 768);
}

function drawCrop(source, canvas, x, y, cropWidth, cropHeight, outputWidth) {
    canvas.width = outputWidth;
    canvas.height = Math.max(1, Math.round(canvas.width * cropHeight / cropWidth));
    canvas.getContext("2d").drawImage(source, x, y, cropWidth, cropHeight, 0, 0, canvas.width, canvas.height);
}
