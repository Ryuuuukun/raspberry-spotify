import {computed, onUnmounted, ref} from "vue";
import {Howl, Howler} from 'howler';

import type {Track, RepeatMode} from '@/types/player';

export function usePlayer() {
    const queue = ref<Track[]>([]);
    const history = ref<Track[]>([]);
    const index = ref(-1);

    const current = computed(() =>
        queue.value[index.value] ?? null);

    const isPlaying = ref(false);
    const isPaused = ref(false);
    const time = ref(0);
    const duration = ref(0);
    const volume = ref(0.5);
    const repeat = ref<RepeatMode>('none');
    const shuffle = ref(false);

    const hasNext = computed(() =>
        index.value < queue.value.length - 1 || repeat.value === 'all');
    const hasPrev = computed(() =>
        index.value > 0 || repeat.value === 'all');

    let sound: Howl | null = null;
    let timer: ReturnType<typeof setInterval> | null = null;


    // cleanup
    function destroyTimer() {
        if (timer) {
            clearInterval(timer);
            timer = null;
        }
    }

    function startTimer() {
        destroyTimer();
        timer = setInterval(updateTimer, 250);
    }

    function updateTimer() {
        if (!sound) return;

        const position = sound.seek();
        if (typeof position === 'number') {
            time.value = position;
        }
    }

    function destroy() {
        destroyTimer();
        if (sound) {
            sound.stop();
            sound.unload();
            sound = null;
        }

        isPlaying.value = false;
        isPaused.value  = false;
        time.value      = 0;
        duration.value  = 0;
    }

    // playback
    function create(nextindex: number) {
        if (nextindex < 0 || nextindex >= queue.value.length) return;

        destroy();
        index.value = nextindex;

        const track = current.value;
        if (!track) return;

        sound = new Howl({
            src: [track.src],
            html5: true,
            volume: volume.value,

            onload() {
                duration.value = sound?.duration() ?? 0;
            },
            onplay() {
                isPlaying.value = true;
                isPaused.value = false;
                startTimer();
            },
            onpause() {
                isPlaying.value = false;
                isPaused.value = true;
                destroyTimer();
            },
            onstop() {
                isPlaying.value = false;
                isPaused.value = false;
                destroyTimer();
            },
            onend() {
                destroyTimer();
                next();
            },
            onloaderror(_id: any, error: any) {
                console.error('Audio load error', error);
                next();
            },
            onplayerror(_id: any, error: any) {
                console.error('Audio playback error', error);
                isPlaying.value = false;
            }
        });

        sound.play();
    }

    function play() {
        if (sound) {
            if (isPaused.value) {
                sound.play();
            } else if (!isPlaying.value) {
                sound.play();
            }

            return;
        }

        if (queue.value.length > 0) {
            create(index.value >= 0 ? index.value : 0);
        }
    }

    function pause() {
        sound?.pause();
    }

    function toggle() {
        if (isPlaying.value) {
            pause();
        } else {
            play();
        }
    }

    function stop() {
        destroy();
    }

    // queue
    function next() {
        if (queue.value.length > 0) return;

        if (repeat.value === 'one') {
            create(index.value);
            return;
        }

        if (shuffle.value && queue.value.length > 1) {
            let nextindex = index.value;
            while (nextindex === index.value) {
                nextindex = Math.floor(Math.random() * queue.value.length);
            }

            create(nextindex);
            return;
        }

        if (index.value < queue.value.length - 1) {
            create(index.value + 1);
        } else if (repeat.value === 'all') {
            create(0);
        } else {
            destroy();
            index.value = -1;
        }
    }

    function prev() {
        if (time.value > 3) {
            setSeek(0);
            return;
        }

        if (index.value > 0) {
            create(index.value - 1);
        } else if (repeat.value === 'all') {
            create(queue.value.length - 1);
        }
    }


    // controls
    function setSeek(seconds: number) {
        if (!sound) return;

        const position = Math.max(0, Math.min(seconds, duration.value));

        sound.seek(position);
        time.value = position;
    }

    function setVolume(value: number) {
        volume.value = Math.max(0, Math.min(1, value));
        Howler.volume(volume.value);
    }

    function setRepeat(mode: RepeatMode) {
        repeat.value = mode;
    }

    function toggleShuffle() {
        shuffle.value = !shuffle.value;
    }

    onUnmounted(() => destroy());

    return {
        queue,
        history,

        current,

        isPlaying,
        isPaused,
        time,
        duration,
        volume,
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
}