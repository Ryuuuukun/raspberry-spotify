import {computed, ref} from 'vue';
import {defineStore, storeToRefs} from 'pinia';
import {Howl, Howler} from 'howler';

import type {RepeatMode} from '@/types/player';
import type {Track} from "@/types/track.ts";

import {client} from "@/api/axios.ts";

export const usePlayerStore = defineStore('player', () => {
    // State
    const queue = ref<Track[]>([]);
    const history = ref<Track[]>([]);
    const index = ref(-1);

    const current = computed(() => queue.value[index.value] ?? null);

    const isPlaying = ref(false);
    const isPaused = ref(false);
    const time = ref(0);
    const duration = ref(0);
    const lastvolume = ref(0.5);
    const volume = ref(0.5);
    const repeat = ref<RepeatMode>('none');
    const shuffle = ref(false);

    const hasNext = computed(
        () => index.value < queue.value.length - 1 || repeat.value === 'all',
    );

    const hasPrev = computed(
        () => index.value > 0 || repeat.value === 'all',
    );

    // Private state
    let sound: Howl | null = null;
    let timer: ReturnType<typeof setInterval> | null = null;
    let requestId = 0;

    // Timer
    function destroyTimer() {
        if (timer) {
            clearInterval(timer);
            timer = null;
        }
    }

    function startTimer() {
        destroyTimer();
        timer = setInterval(updateTimer, 100);
    }

    function updateTimer() {
        if (!sound) return;

        const position = sound.seek();

        if (typeof position === 'number') {
            time.value = position;
        }
    }

    // Audio cleanup
    function destroy() {
        requestId++;
        destroyTimer();

        if (sound) {
            sound.stop();
            sound.unload();
            sound = null;
        }

        isPlaying.value = false;
        isPaused.value = false;
        time.value = 0;
        duration.value = 0;
    }

    // Playback
    async function create(nextIndex: number) {
        if (nextIndex < 0 || nextIndex >= queue.value.length) return;

        destroy();

        index.value = nextIndex;

        const track = current.value;
        if (!track) return;

        const currentRequestId = requestId;

        const { data } = await client.get(
            `/api/stream/tracks/${track.id}/link`,
        );

        if (currentRequestId !== requestId) return;

        if (!data) {
            throw new Error(`Could not find track with id ${track.id}`);
        }

        const howl = new Howl({
            src: [data.url],
            html5: true,
            volume: volume.value,

            onload() {
                if (sound !== howl) return;
                duration.value = howl.duration();
            },

            onplay() {
                if (sound !== howl) return;

                isPlaying.value = true;
                isPaused.value = false;
                startTimer();
            },

            onpause() {
                if (sound !== howl) return;

                isPlaying.value = false;
                isPaused.value = true;
                destroyTimer();
            },

            onstop() {
                if (sound !== howl) return;

                isPlaying.value = false;
                isPaused.value = false;
                destroyTimer();
            },

            onend() {
                if (sound !== howl) return;

                destroyTimer();
                void next();
            },

            onloaderror(_id, error) {
                if (sound !== howl) return;

                console.error('Audio load error', error);
                void next();
            },

            onplayerror(_id, error) {
                if (sound !== howl) return;

                console.error('Audio playback error', error);
                isPlaying.value = false;
            },
        });

        sound = howl;
        howl.play();
    }

    async function play() {
        if (sound) {
            if (isPaused.value || !isPlaying.value) {
                sound.play();
            }

            return;
        }

        if (queue.value.length > 0) {
            await create(index.value >= 0 ? index.value : 0);
        }
    }

    function pause() {
        sound?.pause();
    }

    async function toggle() {
        if (sound) {
            isPlaying.value
                ? sound.pause()
                : sound.play();

            return;
        }

        if (isPlaying.value) {
            pause();
        } else {
            await play();
        }
    }

    function stop() {
        destroy();
    }

    // Queue
    async function next() {
        if (repeat.value === 'one') {
            await create(index.value);
            return;
        }

        if (shuffle.value && queue.value.length > 1) {
            let nextIndex = index.value;

            while (nextIndex === index.value) {
                nextIndex = Math.floor(
                    Math.random() * queue.value.length,
                );
            }

            await create(nextIndex);
            return;
        }

        if (index.value < queue.value.length - 1) {
            await create(index.value + 1);
        } else {
            await create(0);
        }
    }

    async function prev() {
        if (time.value > 3) {
            setSeek([0]);
            return;
        }

        if (index.value > 0) {
            await create(index.value - 1);
        } else if (repeat.value === 'all') {
            await create(queue.value.length - 1);
        }
    }

    // Controls
    function setSeek(value?: number[]) {
        if (!sound || !value) return;

        const seconds = value[0] ?? 0;
        const position = Math.max(
            0,
            Math.min(seconds, duration.value),
        );

        sound.seek(position);
        time.value = position;
    }

    function setVolume(value?: number[]) {
        if (!value) return;

        lastvolume.value = volume.value;
        volume.value = Math.max(0, Math.min(1, value[0]));
        Howler.volume(volume.value);
    }

    function setRepeat(mode: RepeatMode) {
        repeat.value = mode;
    }

    function toggleShuffle() {
        shuffle.value = !shuffle.value;
    }

    return {
        queue,
        history,
        index,
        current,

        isPlaying,
        isPaused,
        time,
        duration,
        volume,
        lastvolume,
        repeat,
        shuffle,

        hasNext,
        hasPrev,

        create,
        play,
        stop,
        pause,
        toggle,

        next,
        prev,

        setSeek,
        setVolume,
        setRepeat,
        toggleShuffle,
    };
});

export function usePlayer() {
    const store = usePlayerStore();
    const state = storeToRefs(store);

    return {
        ...state,

        create: store.create,
        play: store.play,
        stop: store.stop,
        pause: store.pause,
        toggle: store.toggle,

        next: store.next,
        prev: store.prev,

        setSeek: store.setSeek,
        setVolume: store.setVolume,
        setRepeat: store.setRepeat,
        toggleShuffle: store.toggleShuffle,
    };
}