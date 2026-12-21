import {computed, ref} from 'vue';
import {defineStore} from 'pinia';
import {Howl, Howler} from 'howler';

import type {RepeatMode} from '@/types/player';
import type {Playlist} from "@/types/playlist.ts";
import type {Track} from "@/types/track.ts";

import {client} from "@/api/axios.ts";

function shuffleArray<T>(items: T[]): T[] {
    const result = [...items]

    for (let i = result.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1))
        ;[result[i], result[j]] = [result[j], result[i]]
    }

    return result
}

export const usePlayerStore = defineStore('player', () => {
    const playlist = ref<Playlist | null>(null);
    const tracks = ref<Track[]>([]);

    const loading = ref(false);

    const map = computed<Map<string, Track>>(() =>
        new Map(tracks.value.map(track => [track.id, track])));

    const currentId = ref<string | null>(null);
    const historyIds = ref<string[]>([]);
    const upcomingIds = ref<string[]>([]);

    const current = computed(() =>
        currentId.value ? map.value.get(currentId.value) ?? null : null);

    const history = computed<Track[]>(() =>
        historyIds.value.map(id => map.value.get(id))
            .filter(e => e !== undefined));

    const upcoming = computed<Track[]>(() =>
        upcomingIds.value.map(id => map.value.get(id))
            .filter(e => e !== undefined));

    const playing = ref(false);
    const paused = ref(false);

    const time = ref(0);
    const duration = ref(0);
    const volume = ref(0.5);
    const lastvolume = ref(0.5);

    const repeat = ref<RepeatMode>('none');
    const shuffle = ref(false);

    let sound: Howl | null = null;
    let timer: ReturnType<typeof setInterval> | null = null;

    let playbackVersion = 0;

    // Timer

    function destroySeek() {
        if (timer) {
            clearInterval(timer);
            timer = null;
        }
    }

    function startSeek() {
        destroySeek();
        timer = setInterval(updateSeek, 100);
    }

    function updateSeek() {
        if (sound) {
            const position = sound.seek();
            if (typeof position === 'number') {
                time.value = position;
            }
        }
    }

    // Player

    function destroy() {
        playbackVersion++;

        destroySeek();

        const oldSound = sound;
        sound = null;

        if (oldSound) {
            oldSound.stop();
            oldSound.unload();
        }

        playing.value = false;
        paused.value = false;

        time.value = 0;
        duration.value = 0;
    }

    async function create() {
        const track = current.value;
        if (!track) return;

        destroy();

        const version = playbackVersion;
        const isCurrent = () => version === playbackVersion;

        loading.value = true;

        try {
            const data = (await client
                .get(`/api/stream/tracks/${track.id}/link`)).data;

            if (!isCurrent()) return;

            setVolume([volume.value]);
            const howl = new Howl({
                src: [data.url],
                html5: false,
                volume: volume.value,

                onload() {
                    if (!isCurrent()) return;
                    duration.value = howl.duration();
                },
                onplay() {
                    if (!isCurrent()) return;
                    playing.value = true;
                    paused.value = false;
                    startSeek();
                },
                onpause() {
                    if (!isCurrent()) return;
                    playing.value = false;
                    paused.value = true;
                    destroySeek();
                },
                onstop() {
                    if (!isCurrent()) return;
                    playing.value = false;
                    paused.value = false;
                    destroySeek();
                },
                onend() {
                    if (!isCurrent()) return;

                    destroySeek();
                    if (repeat.value === 'one') {
                        create();
                    } else {
                        next();
                    }
                },
                onloaderror(_, error) {
                    if (!isCurrent()) return;

                    console.error('Audio load error', error);
                    next();
                },
                onplayerror(_, error) {
                    if (!isCurrent()) return;

                    console.error('Audio playback error', error);
                    playing.value = false;
                }
            });

            sound = howl;
            howl.play();
        } finally {
            if (isCurrent()) {
                loading.value = false;
            }
        }
    }

    async function play(id?: string) {
        if (id) {
            const track = map.value.get(id);
            if (!track) return;

            const index = upcomingIds.value.indexOf(track.id);
            upcomingIds.value.splice(0, index + 1);
            if (upcomingIds.value.length === 0) {
                upcomingIds.value = tracks.value
                    .map(track => track.id)
                    .filter(_id => _id !== id);
                if (shuffle.value) {
                    shuffleArray(upcomingIds.value);
                }
            }

            if (currentId.value) {
                historyIds.value.push(currentId.value);
            }

            currentId.value = id;
            await create();
        } else if (sound) {
            if (paused.value || !playing.value) {
                sound.play();
            }
        } else {
            await next();
        }
    }

    function pause() {
        sound?.pause();
    }

    async function toggle() {
        playing.value ? pause() : await play();
    }

    async function next() {
        if (loading.value || !playlist.value) return;
        if (repeat.value === 'one') repeat.value = 'none';

        if (!sound || upcomingIds.value.length === 0 && repeat.value === 'all') {
            upcomingIds.value = tracks.value.map(track => track.id);
            if (shuffle.value) {
                upcomingIds.value = shuffleArray(upcomingIds.value);
            }
        }

        const id = upcomingIds.value.shift();
        if (id) {
            if (currentId.value) {
                historyIds.value.push(currentId.value);
            }

            currentId.value = id;
            await create();
        } else {
            destroy();
        }
    }

    async function prev() {
        if (currentId.value && time.value > 0.5) {
            setSeek([0]);
        }

        if (loading.value || !playlist.value) return;

        if (shuffle.value) {
            const track = tracks.value[Math.floor(Math.random() * tracks.value.length)];
            if (currentId.value) {
                historyIds.value.push(currentId.value);
            }

            currentId.value = track.id;
            await create();
        } else {
            let index = tracks.value.findIndex(track => track.id === currentId.value) - 1;
            if (index >= 0 || index < 0 && repeat.value === 'all') {
                index = index < 0 ? tracks.value.length - 1 : index;

                if (currentId.value) {
                    historyIds.value.push(currentId.value);
                    upcomingIds.value.unshift(currentId.value);
                }
                currentId.value = tracks.value[index].id;
                await create();
            }
        }
    }

    // Controls

    function setSeek(value?: number[]) {
        if (!sound || !value) return;

        const seconds = value[0] ?? 0;
        const position = Math.max(
            0, Math.min(seconds, duration.value),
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

    function setShuffle(value: boolean) {
        if (shuffle.value !== value) {
            shuffle.value = value;
            if (value) {
                upcomingIds.value = shuffleArray(upcomingIds.value);
            } else {
                const order = new Map(tracks.value.map((track, index) => [track.id, index]));
                upcomingIds.value.sort((a, b) =>
                    (order.get(a) ?? 0) - (order.get(b) ?? 0));
            }
        }
    }

    async function playPlaylist(p: Playlist, id?: string) {
        destroy();

        if (p.tracks.length > 0) {
            playlist.value = p;
            tracks.value = [...p.tracks]
                .sort((a, b) => a.position - b.position)
                .map(item => item.track);
            upcomingIds.value = tracks.value.map(track => track.id);

            await play(id);
        }
    }

    async function playTrack(track: Track) {
        destroy();

        playlist.value = null;
        tracks.value = [track];
        upcomingIds.value = [];

        currentId.value = track.id;
        await create();
    }

    // Queue

    function add(track: Track) {
        if (!playlist.value) return;

        if (!map.value.has(track.id)) {
            tracks.value.push(track);
        }
        upcomingIds.value.unshift(track.id);
    }

    function remove(id: string) {
        if (!playlist.value) return;

        upcomingIds.value = upcomingIds.value.filter(trackId => trackId !== id);
    }

    return {
        playlist,
        tracks,

        playing,
        paused,

        time,
        duration,
        volume,
        lastvolume,

        shuffle,
        repeat,

        upcoming,
        current,
        history,

        play,
        pause,
        toggle,
        next,
        prev,

        setSeek,
        setVolume,
        setRepeat,
        setShuffle,

        playPlaylist,
        playTrack,

        add,
        remove
    };
});