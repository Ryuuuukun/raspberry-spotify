import { onUnmounted, ref } from 'vue';

type DirectionMode = 'both' | 'up' | 'down';
type RGB = readonly [number, number, number];

interface LobeState {
    // Values derived from the lobe index and reused between frames.
    t: number;
    seed: number;
    seedY: number;
    sizeNoise: number;
    angleBase: number;
    strength: number;
    side: -1 | 1;

    // Values updated once per frame.
    x: number;
    y: number;
    cos: number;
    sin: number;
    invRx2: number;
    invRy2: number;
}

const MAX_DPR = 2;
const MAX_FIELD_WIDTH = 420;
const MIN_FIELD_WIDTH = 220;
const FRAME_INTERVAL = 1000 / 30;

// Lookup tables replace millions of per-pixel Math.exp calls.
const GAUSSIAN_SIZE = 2048;
const GAUSSIAN_MAX_Q = 12;
const GAUSSIAN_SCALE = (GAUSSIAN_SIZE - 1) / GAUSSIAN_MAX_Q;
const gaussianLut = new Float32Array(GAUSSIAN_SIZE);
for (let i = 0; i < GAUSSIAN_SIZE; i++) {
    gaussianLut[i] = Math.exp(-1.8 * (i / GAUSSIAN_SCALE));
}

const DENSITY_SIZE = 8192;
const DENSITY_MAX_SUM = 16;
const DENSITY_SCALE = (DENSITY_SIZE - 1) / DENSITY_MAX_SUM;
const densityLut = new Float32Array(DENSITY_SIZE);
for (let i = 0; i < DENSITY_SIZE; i++) {
    densityLut[i] = 1 - Math.exp(-((i / DENSITY_SCALE) * 1.25));
}

const PALETTE_SIZE = 1024;

const clamp = (value: number, min: number, max: number) =>
    Math.max(min, Math.min(max, value));

const lerp = (a: number, b: number, t: number) => a + (b - a) * t;

function parseHexColor(value: string): RGB {
    const hex = value.trim().replace(/^#/, '');

    if (/^[0-9a-f]{3}$/i.test(hex)) {
        return [
            parseInt(hex[0] + hex[0], 16),
            parseInt(hex[1] + hex[1], 16),
            parseInt(hex[2] + hex[2], 16),
        ];
    }

    if (/^[0-9a-f]{6}$/i.test(hex)) {
        return [
            parseInt(hex.slice(0, 2), 16),
            parseInt(hex.slice(2, 4), 16),
            parseInt(hex.slice(4, 6), 16),
        ];
    }

    return [255, 255, 255];
}

/**
 * Vue composable for the animated liquid / metaball Canvas effect.
 * Public API remains compatible with the previous usePlay() implementation.
 */
export function usePlaylistCover() {
    const canvas = ref<HTMLCanvasElement | null>(null);
    const context = ref<CanvasRenderingContext2D | null>(null);
    const running = ref(false);

    // Public animation settings.
    const speed = ref(15);
    const maxPetals = ref(14);
    const startRadius = ref(20);
    const maxRadius = ref(900);

    // Effect center.
    const centerX = ref(0.5);
    const centerY = ref(0.5);
    const centerOffsetX = ref(0);
    const centerOffsetY = ref(0);

    // Shape proportions.
    const horizontalAxisRatio = ref(1.2);
    const verticalAxisMinRatio = ref(0.6);
    const directionMode = ref<DirectionMode>('both');

    // Post-processing.
    const blur = ref(30);
    const grain = ref(0.1);

    const gradientColors = ref<string[]>([
        '#465F27',
        '#748735',
        '#D88B41',
        '#F7675D',
        '#8F84F5',
        '#B9BFFF',
        '#E5F5FF',
        '#9AE6EC',
        '#42C0C6',
    ]);

    let width = 0;
    let height = 0;
    let dpr = 1;
    let raf = 0;
    let startTime = 0;
    let lastFrameTime = 0;

    let resizeObserver: ResizeObserver | null = null;
    let resizeTarget: HTMLElement | null = null;

    // Low-resolution field buffer. The output Canvas scales it smoothly.
    let fieldCanvas: HTMLCanvasElement | null = null;
    let fieldContext: CanvasRenderingContext2D | null = null;
    let fieldImage: ImageData | null = null;
    let fieldWidth = 0;
    let fieldHeight = 0;

    // Static grain layer, regenerated only when the Canvas dimensions change.
    let noiseCanvas: HTMLCanvasElement | null = null;
    let noiseContext: CanvasRenderingContext2D | null = null;

    // Reused typed arrays for separable domain-warp calculations.
    // Trigonometric addition identities preserve the original 2D warp while
    // moving its sine/cosine calls out of the per-pixel loop.
    let xCoordinates = new Float32Array(0);
    let yCoordinates = new Float32Array(0);
    let xSin31 = new Float32Array(0);
    let xCos31 = new Float32Array(0);
    let xSin12 = new Float32Array(0);
    let xSin25 = new Float32Array(0);
    let xCos25 = new Float32Array(0);
    let ySin17 = new Float32Array(0);
    let ySin31 = new Float32Array(0);
    let yCos31 = new Float32Array(0);
    let ySin25 = new Float32Array(0);
    let yCos25 = new Float32Array(0);

    // Palette is expanded into a LUT only when gradientColors changes.
    const paletteLut = new Uint8Array(PALETTE_SIZE * 3);
    let paletteSignature = '';

    // Lobe objects are reused; trigonometry and inverse radii are calculated once per lobe/frame.
    let lobes: LobeState[] = [];
    let lobeCount = 0;

    function createLayers() {
        if (!fieldCanvas) {
            fieldCanvas = document.createElement('canvas');
            fieldContext = fieldCanvas.getContext('2d', { alpha: true });
        }

        if (!noiseCanvas) {
            noiseCanvas = document.createElement('canvas');
            noiseContext = noiseCanvas.getContext('2d', { alpha: false });
        }
    }

    function set(
        cnv: HTMLCanvasElement,
        ctx: CanvasRenderingContext2D,
        container: HTMLElement | null = cnv.parentElement,
    ) {
        canvas.value = cnv;
        context.value = ctx;
        resizeTarget = container ?? cnv;

        createLayers();
        resizeObserver?.disconnect();
        resizeObserver = null;

        resize();

        if (typeof ResizeObserver !== 'undefined') {
            resizeObserver = new ResizeObserver(resize);
            resizeObserver.observe(resizeTarget);
        }
    }

    function resize() {
        const cnv = canvas.value;
        const ctx = context.value;
        if (!cnv || !ctx) return;

        const rect = (resizeTarget ?? cnv).getBoundingClientRect();
        if (rect.width <= 0 || rect.height <= 0) return;

        width = rect.width;
        height = rect.height;
        dpr = Math.min(window.devicePixelRatio || 1, MAX_DPR);

        const pixelWidth = Math.max(1, Math.round(width * dpr));
        const pixelHeight = Math.max(1, Math.round(height * dpr));

        // Resizing the backing store resets context state, so restore it here.
        if (cnv.width !== pixelWidth || cnv.height !== pixelHeight) {
            cnv.width = pixelWidth;
            cnv.height = pixelHeight;
        }

        ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        ctx.imageSmoothingEnabled = true;
        ctx.imageSmoothingQuality = 'high';

        // Keep pixel work bounded on large displays.
        fieldWidth = Math.min(
            MAX_FIELD_WIDTH,
            Math.max(MIN_FIELD_WIDTH, Math.round(width * 0.34)),
        );
        fieldHeight = Math.max(1, Math.round(fieldWidth * height / width));

        if (fieldCanvas && fieldContext) {
            if (fieldCanvas.width !== fieldWidth || fieldCanvas.height !== fieldHeight) {
                fieldCanvas.width = fieldWidth;
                fieldCanvas.height = fieldHeight;
            }
            fieldContext.imageSmoothingEnabled = true;
            fieldContext.imageSmoothingQuality = 'high';
            fieldImage = fieldContext.createImageData(fieldWidth, fieldHeight);
        }

        xCoordinates = new Float32Array(fieldWidth);
        xSin31 = new Float32Array(fieldWidth);
        xCos31 = new Float32Array(fieldWidth);
        xSin12 = new Float32Array(fieldWidth);
        xSin25 = new Float32Array(fieldWidth);
        xCos25 = new Float32Array(fieldWidth);

        yCoordinates = new Float32Array(fieldHeight);
        ySin17 = new Float32Array(fieldHeight);
        ySin31 = new Float32Array(fieldHeight);
        yCos31 = new Float32Array(fieldHeight);
        ySin25 = new Float32Array(fieldHeight);
        yCos25 = new Float32Array(fieldHeight);

        if (noiseCanvas && noiseContext) {
            const noiseWidth = Math.max(1, Math.round(pixelWidth * 0.8));
            const noiseHeight = Math.max(1, Math.round(pixelHeight * 0.8));

            if (noiseCanvas.width !== noiseWidth || noiseCanvas.height !== noiseHeight) {
                noiseCanvas.width = noiseWidth;
                noiseCanvas.height = noiseHeight;
                createNoise();
            } else if (!noiseCanvas.dataset.generated) {
                createNoise();
            }
        }

        const elapsed = running.value ? Math.max(0, (performance.now() - startTime) / 1000) : 0;
        drawFrame(elapsed);
    }

    function ensureLobes(count: number) {
        if (count === lobeCount) return;

        lobeCount = count;
        lobes = new Array<LobeState>(count);

        for (let i = 0; i < count; i++) {
            const seed = i * 2.399963229728653;
            lobes[i] = {
                t: count === 1 ? 0.5 : i / (count - 1),
                seed,
                seedY: Math.sin(seed * 0.72),
                sizeNoise: 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(seed * 1.31 + 0.7)),
                angleBase: Math.sin(seed * 0.61) * 0.28,
                strength: 0.72 + (i % 5) * 0.09,
                side: i % 2 === 0 ? -1 : 1,
                x: 0,
                y: 0,
                cos: 1,
                sin: 0,
                invRx2: 1,
                invRy2: 1,
            };
        }
    }

    function updateLobes(phase: number) {
        const count = clamp(Math.floor(maxPetals.value), 3, 32);
        ensureLobes(count);

        const minDimension = Math.max(1, Math.min(width, height));
        const minRadius = clamp(startRadius.value / minDimension, 0.012, 0.09);
        const maxLobeRadius = clamp(maxRadius.value / minDimension * 0.19, 0.055, 0.19);
        const spreadX = clamp(maxRadius.value / Math.max(width, height), 0.16, 0.52);
        const axisRatio = Math.max(1.001, horizontalAxisRatio.value);
        const spreadY = spreadX / axisRatio;
        const verticalScale = clamp(verticalAxisMinRatio.value, 0.08, 1.25);
        const direction = directionMode.value;
        const cx = centerX.value + centerOffsetX.value / Math.max(1, width);
        const cy = centerY.value + centerOffsetY.value / Math.max(1, height);

        for (let i = 0; i < count; i++) {
            const lobe = lobes[i];
            const directionSign = direction === 'up'
                ? -1
                : direction === 'down'
                    ? 1
                    : lobe.side;

            const baseX = (lobe.t - 0.5) * spreadX * 1.85;
            const baseY = direction === 'both'
                ? lobe.seedY * spreadY * 0.34
                : directionSign * spreadY * (0.12 + (i % 4) * 0.065);

            const radius = lerp(minRadius * 2.2, maxLobeRadius, lobe.sizeNoise);
            const p = phase + lobe.seed;
            const angle = lobe.angleBase + Math.sin(p) * 0.045;
            const rx = radius * axisRatio * (1 + Math.sin(p * 0.9) * 0.035);
            const ry = radius * verticalScale * (1 + Math.cos(p * 1.07) * 0.055);

            lobe.x = cx + baseX + Math.sin(p) * spreadX * (0.012 + (i % 3) * 0.004);
            lobe.y = cy + baseY + Math.cos(p * 0.83) * spreadY * (0.025 + (i % 4) * 0.007);
            lobe.cos = Math.cos(angle);
            lobe.sin = Math.sin(angle);
            lobe.invRx2 = 1 / Math.max(0.001, rx * rx);
            lobe.invRy2 = 1 / Math.max(0.001, ry * ry);
        }
    }

    function updatePaletteLut() {
        const colors = gradientColors.value;
        const signature = colors.join('|');
        if (signature === paletteSignature) return;
        paletteSignature = signature;

        const parsed: RGB[] = colors.length
            ? colors.map(parseHexColor)
            : [[255, 255, 255]];

        const last = parsed.length - 1;

        for (let i = 0; i < PALETTE_SIZE; i++) {
            const position = (i / (PALETTE_SIZE - 1)) * last;
            const index = Math.min(last - 1, Math.floor(position));
            const t = last === 0 ? 0 : position - index;
            const a = parsed[Math.max(0, index)];
            const b = parsed[Math.min(last, index + 1)];
            const offset = i * 3;

            paletteLut[offset] = Math.round(lerp(a[0], b[0], t));
            paletteLut[offset + 1] = Math.round(lerp(a[1], b[1], t));
            paletteLut[offset + 2] = Math.round(lerp(a[2], b[2], t));
        }
    }

    function updateWarpCoordinates(phase: number) {
        const phase2 = phase * 2;

        for (let x = 0; x < fieldWidth; x++) {
            const nx = x / fieldWidth;
            xCoordinates[x] = nx;
            xSin31[x] = Math.sin(nx * 31 - phase2);
            xCos31[x] = Math.cos(nx * 31 - phase2);
            xSin12[x] = Math.sin(nx * 12 - phase);
            xSin25[x] = Math.sin(nx * 25 + phase2);
            xCos25[x] = Math.cos(nx * 25 + phase2);
        }

        for (let y = 0; y < fieldHeight; y++) {
            const ny = y / fieldHeight;
            yCoordinates[y] = ny;
            ySin17[y] = Math.sin(ny * 17 + phase);
            ySin31[y] = Math.sin(ny * 31);
            yCos31[y] = Math.cos(ny * 31);
            ySin25[y] = Math.sin(ny * 25);
            yCos25[y] = Math.cos(ny * 25);
        }
    }

    function renderField(phase: number) {
        const ctx = fieldContext;
        const image = fieldImage;
        if (!ctx || !image || !fieldWidth || !fieldHeight) return;

        updatePaletteLut();
        updateLobes(phase);
        updateWarpCoordinates(phase);

        const data = image.data;
        const lobesLength = lobes.length;
        const widthPx = fieldWidth;
        const heightPx = fieldHeight;
        const phase2 = phase * 2;
        const phase3 = phase * 3;

        for (let py = 0; py < heightPx; py++) {
            const rowOffset = py * widthPx * 4;
            const sin17 = ySin17[py];
            const sin31Y = ySin31[py];
            const cos31Y = yCos31[py];
            const sin25Y = ySin25[py];
            const cos25Y = yCos25[py];
            const y = yCoordinates[py];

            for (let px = 0; px < widthPx; px++) {
                // Same domain-warp equations as the initial implementation, evaluated
                // with precomputed 1D sine/cosine tables (sin(a+b) identities).
                const wx = xCoordinates[px]
                    + 0.006 * sin17
                    + 0.003 * (xSin31[px] * cos31Y + xCos31[px] * sin31Y);
                const wy = y
                    + 0.009 * xSin12[px]
                    + 0.004 * (xSin25[px] * cos25Y - xCos25[px] * sin25Y);
                let sum = 0;

                for (let j = 0; j < lobesLength; j++) {
                    const lobe = lobes[j];
                    const dx = wx - lobe.x;
                    const dy = wy - lobe.y;
                    const lx = dx * lobe.cos + dy * lobe.sin;
                    const ly = -dx * lobe.sin + dy * lobe.cos;
                    const q = lx * lx * lobe.invRx2 + ly * ly * lobe.invRy2;

                    if (q < GAUSSIAN_MAX_Q) {
                        const index = Math.min(GAUSSIAN_SIZE - 1, (q * GAUSSIAN_SCALE) | 0);
                        sum += lobe.strength * gaussianLut[index];
                    }
                }

                const pixelIndex = rowOffset + px * 4;

                // Outside the feathered silhouette the pixel is fully transparent.
                if (sum < 0.0146) {
                    data[pixelIndex + 3] = 0;
                    continue;
                }

                const densityIndex = Math.min(
                    DENSITY_SIZE - 1,
                    (sum * DENSITY_SCALE) | 0,
                );
                const density = densityLut[densityIndex];

                const flow =
                    0.018 * Math.sin(wx * 21 + wy * 13 - phase2) +
                    0.012 * Math.sin(wy * 29 - wx * 9 + phase3);

                const highlightSin = Math.max(
                    0,
                    Math.sin(wx * 8 - wy * 5 + phase2),
                );
                const h2 = highlightSin * highlightSin;
                const h4 = h2 * h2;
                const h10 = h4 * h4 * h2;
                const highlight = h10 * 0.035;

                const value = clamp(density * 0.94 + flow + highlight, 0, 1);
                const paletteIndex = (value * (PALETTE_SIZE - 1)) | 0;
                const paletteOffset = paletteIndex * 3;

                data[pixelIndex] = paletteLut[paletteOffset];
                data[pixelIndex + 1] = paletteLut[paletteOffset + 1];
                data[pixelIndex + 2] = paletteLut[paletteOffset + 2];

                const alphaT = clamp((density - 0.018) / 0.132, 0, 1);
                data[pixelIndex + 3] = Math.round(alphaT * alphaT * (3 - 2 * alphaT) * 255);
            }
        }

        ctx.putImageData(image, 0, 0);
    }

    function createNoise() {
        const cnv = noiseCanvas;
        const ctx = noiseContext;
        if (!cnv || !ctx) return;

        const image = ctx.createImageData(cnv.width, cnv.height);
        const data = image.data;

        for (let i = 0; i < data.length; i += 4) {
            const value = Math.random() * 255;
            data[i] = value;
            data[i + 1] = value;
            data[i + 2] = value;
            data[i + 3] = 255;
        }

        ctx.putImageData(image, 0, 0);
        cnv.dataset.generated = 'true';
    }

    function drawNoise(ctx: CanvasRenderingContext2D) {
        const noise = noiseCanvas;
        const amount = grain.value;
        if (!noise || amount <= 0) return;

        ctx.globalCompositeOperation = 'soft-light';
        ctx.globalAlpha = clamp(amount, 0, 1);
        ctx.filter = 'none';
        ctx.drawImage(noise, 0, 0, width, height);
    }

    function compositeField(ctx: CanvasRenderingContext2D) {
        const source = fieldCanvas;
        if (!source) return;

        const amount = Math.max(0, blur.value);

        // Two glow passes + one sharp pass. Context state is set directly to avoid
        // repeated save()/restore() allocations in the animation loop.
        if (amount > 0) {
            ctx.globalCompositeOperation = 'screen';
            ctx.globalAlpha = 0.58;
            ctx.filter = `blur(${amount * 1.8}px)`;
            ctx.drawImage(source, 0, 0, width, height);

            ctx.globalAlpha = 0.38;
            ctx.filter = `blur(${amount * 0.65}px)`;
            ctx.drawImage(source, 0, 0, width, height);
        }

        ctx.globalCompositeOperation = 'source-over';
        ctx.globalAlpha = 1;
        ctx.filter = 'none';
        ctx.drawImage(source, 0, 0, width, height);
    }

    function drawFrame(elapsedSeconds: number) {
        const ctx = context.value;
        if (!ctx || !fieldContext || !width || !height) return;

        const normalizedSpeed = Math.max(0, speed.value) / 15;
        const phase = elapsedSeconds * normalizedSpeed * (Math.PI * 2 / 4);

        renderField(phase);

        // A solid fill is sufficient; clearRect() before fillRect() is redundant.
        ctx.globalCompositeOperation = 'source-over';
        ctx.globalAlpha = 1;
        ctx.filter = 'none';
        ctx.fillStyle = '#101010';
        ctx.fillRect(0, 0, width, height);

        compositeField(ctx);
        drawNoise(ctx);

        // Leave the context in a predictable state for the host component.
        ctx.globalCompositeOperation = 'source-over';
        ctx.globalAlpha = 1;
        ctx.filter = 'none';
    }

    function render(timestamp: number) {
        if (!running.value) return;

        // The source reference is 30 FPS. Rendering at 30 FPS halves the expensive
        // pixel-field calculations on 60 Hz displays without changing its cadence.
        if (timestamp - lastFrameTime >= FRAME_INTERVAL) {
            const elapsed = Math.max(0, (timestamp - startTime) / 1000);
            drawFrame(elapsed);
            lastFrameTime = timestamp;
        }

        raf = requestAnimationFrame(render);
    }

    function launch() {
        if (running.value || !context.value) return;

        running.value = true;
        startTime = performance.now();
        lastFrameTime = startTime;
        drawFrame(0);
        raf = requestAnimationFrame(render);
    }

    function stop() {
        running.value = false;
        cancelAnimationFrame(raf);
        raf = 0;
        lastFrameTime = 0;
    }

    function reset() {
        stop();
        drawFrame(0);
    }

    onUnmounted(() => {
        stop();
        resizeObserver?.disconnect();
        resizeObserver = null;

        fieldCanvas = null;
        fieldContext = null;
        fieldImage = null;
        noiseCanvas = null;
        noiseContext = null;

        xCoordinates = new Float32Array(0);
        yCoordinates = new Float32Array(0);
        xSin31 = new Float32Array(0);
        xCos31 = new Float32Array(0);
        xSin12 = new Float32Array(0);
        xSin25 = new Float32Array(0);
        xCos25 = new Float32Array(0);
        ySin17 = new Float32Array(0);
        ySin31 = new Float32Array(0);
        yCos31 = new Float32Array(0);
        ySin25 = new Float32Array(0);
        yCos25 = new Float32Array(0);
        lobes = [];
        lobeCount = 0;

        canvas.value = null;
        context.value = null;
    });

    return {
        canvas,
        context,
        running,

        speed,
        maxPetals,
        startRadius,
        maxRadius,

        centerX,
        centerY,
        centerOffsetX,
        centerOffsetY,

        horizontalAxisRatio,
        verticalAxisMinRatio,
        directionMode,

        blur,
        grain,
        gradientColors,

        set,
        resize,
        launch,
        stop,
        reset,
    };
}
