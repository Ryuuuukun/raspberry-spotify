<script setup lang="ts">
import {onBeforeUnmount, onMounted, ref, watch} from 'vue'
import {Howler} from 'howler'

interface Props {
    playing: boolean
    size?: number
}

const props = withDefaults(defineProps<Props>(), {
    size: 24
})

const idleLevels = [0.1, 0.1, 0.1, 0.1, 0.1]
const levels = ref([...idleLevels])

const howlerAPI = Howler as unknown as {
    ctx?: AudioContext
    masterGain?: GainNode
}

let audioContext: AudioContext | null = null
let analyser: AnalyserNode | null = null
let masterGain: GainNode | null = null
let frequencyData: Uint8Array<ArrayBuffer> | null = null
let animationFrame = 0

function setupAnalyser() {
    if (analyser) return

    audioContext = howlerAPI.ctx ?? null
    masterGain = howlerAPI.masterGain ?? null

    if (!audioContext || !masterGain) return

    analyser = audioContext.createAnalyser()
    analyser.fftSize = 1024
    analyser.smoothingTimeConstant = 0.75

    frequencyData = new Uint8Array(
        new ArrayBuffer(analyser.frequencyBinCount)
    )

    masterGain.connect(analyser)
}

function getAverage(fromHz: number, toHz: number): number {
    if (!frequencyData || !audioContext) return 0

    const binHz = audioContext.sampleRate / 1024

    const start = Math.max(1, Math.floor(fromHz / binHz))
    const end = Math.min(
        frequencyData.length,
        Math.ceil(toHz / binHz)
    )

    let sum = 0
    let count = 0

    for (let i = start; i < end; i++) {
        sum += frequencyData[i]!
        count++
    }

    return count ? sum / count : 0
}

function normalize(value: number): number {
    return 0.1 + Math.min(value / 200, 1) * 0.9
}

function animate() {
    if (
        !props.playing ||
        !analyser ||
        !frequencyData ||
        !audioContext
    ) {
        animationFrame = 0
        return
    }

    analyser.getByteFrequencyData(frequencyData)

    const bass = normalize(getAverage(60, 250))
    const mids = normalize(getAverage(250, 1500))
    const highs = normalize(getAverage(1500, 6000))

    const targets = [
        bass,
        mids,
        highs,
        mids,
        bass
    ]

    levels.value = levels.value.map((current, index) => {
        return current + (targets[index]! - current) * 0.3
    })

    animationFrame = requestAnimationFrame(animate)
}

function start() {
    if (!props.playing) return

    setupAnalyser()

    if (!analyser) return

    if (audioContext?.state === 'suspended') {
        void audioContext.resume().catch(() => {})
    }

    if (!animationFrame) {
        animationFrame = requestAnimationFrame(animate)
    }
}

function stop() {
    cancelAnimationFrame(animationFrame)
    animationFrame = 0

    levels.value = [...idleLevels]
}

watch(
    () => props.playing,
    (playing) => {
        if (playing) {
            start()
        } else {
            stop()
        }
    }
)

onMounted(() => {
    if (props.playing) start()
})

onBeforeUnmount(() => {
    stop()

    if (masterGain && analyser) {
        masterGain.disconnect(analyser)
    }

    analyser?.disconnect()

    analyser = null
    frequencyData = null
})
</script>

<template>
  <span
      class="inline-flex shrink-0 items-center justify-center text-primary"
      :style="{
      width: `${size}px`,
      height: `${size}px`,
      gap: `${Math.max(1, size * 0.08)}px`
    }"
      role="img"
      :aria-label="playing ? 'Playing' : 'Paused'"
  >
    <span
        v-for="(level, index) in levels"
        :key="index"
        class="block shrink-0 origin-center rounded-full bg-current transition-[transform] ease-out motion-reduce:transition-none"
        :style="{
        width: `${Math.max(1, size * 0.08)}px`,
        height: `${size * 0.76}px`,
        transform: `scaleY(${level})`,
        transitionDuration: playing ? '75ms' : '320ms'
      }"
    />
  </span>
</template>
