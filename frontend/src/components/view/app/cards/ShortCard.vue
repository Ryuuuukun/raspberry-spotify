<script setup lang="ts">
import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";
import type {User} from "@/types/user.ts";

import {usePlayerStore} from "@/stores/player.ts";
import {computed} from "vue";

const props = withDefaults(
    defineProps<{
        type: 'track' | 'playlist',
        track?: Track,
        playlist?: Playlist,
        showPlaying?: boolean,
    }>(),
    {
        showPlaying: false,
    }
);

const player = usePlayerStore();

const author = computed<User | undefined>(() =>
    props.type === 'track' ? props.track?.author : props.playlist?.owner);
const title  = computed(() =>
    props.type === 'track' ? props.track?.title : props.playlist?.title);

const current = computed(() =>
    props.showPlaying && (props.type === 'track' ?
        player.current && props.track && player.current.id === props.track.id :
        player.playlist && props.playlist && player.playlist.id === props.playlist.id));

const playing = computed<boolean>(() =>
    Boolean(props.showPlaying && current.value && player.playing));

function onPlay() {
    if (current.value) {
        player.toggle();
    } else {
        if (props.type === 'track' && props.playlist && props.track) {
            player.playPlaylist(props.playlist, props.track.id);
        } else if (props.playlist) {
            player.playPlaylist(props.playlist);
        } else if (props.track) {
            player.playTrack(props.track);
        }
    }
}
</script>

<template>
    <button class="px-2 py-1 flex items-center gap-2 rounded-lg hover:bg-muted/40" @dblclick.stop="onPlay">
        <p class="font-medium" :class="{ 'text-primary': playing }">{{ title }}</p>
        <p class="font-normal text-muted-foreground">&bull;</p>
        <p class="font-normal text-muted-foreground">{{ author?.username }}</p>
    </button>
</template>
