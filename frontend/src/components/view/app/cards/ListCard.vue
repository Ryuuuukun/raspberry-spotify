<script setup lang="ts">
import {PlayIcon, PauseIcon} from '@lucide/vue';

import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";
import type {User} from "@/types/user.ts";

import {usePlayerStore} from "@/stores/player.ts";
import {computed} from "vue";
import {cn} from "cn";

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
const cover = computed(() =>
    props.type === 'track' ? props.track?.coverArt : props.playlist?.coverArt);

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
    <button class="group w-full rounded-2xl flex p-1 gap-2 items-center cursor-pointer hover:bg-muted/50" @dblclick.stop="onPlay">
        <button data-vaul-no-drag class="group/cover cursor-pointer relative shrink-0" @click.stop="onPlay">
            <Cover :src="cover" :class="cn(
                'size-15 shadow-2xl',
                'transition-filter duration-200 group-hover/cover:brightness-35',
                (playing) && 'brightness-35'
            )"/>
            <PlayIcon :class="cn(
                'absolute z-10 top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]',
                'fill-foreground stroke-foreground opacity-0',
                'transition-opacity duration-200',
                (!playing) && 'group-hover/cover:opacity-100'
            )"/>
            <PauseIcon :class="cn(
                'absolute z-10 top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]',
                'fill-foreground stroke-foreground opacity-0',
                'transition-opacity duration-200',
                (current && playing) && 'group-hover/cover:opacity-100',
            )"/>
            <PlayingIndicator :playing="playing" :class="cn(
                'absolute z-10 top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%] opacity-0',
                'transition-opacity duration-200 group-hover/cover:opacity-0',
                (playing) && 'opacity-100'
            )"/>
        </button>
        <div class="w-full text-left">
            <p :class="cn(
                'text-md font-medium',
                (current) && 'text-primary'
            )">{{ title }}</p>
            <RouterLink
                :to="{ name: 'Profile', params: { id: author?.id } }"
                class="text-sm text-muted-foreground hover:underline"
            >
                {{ author?.username }}
            </RouterLink>
        </div>
        <slot/>
    </button>
</template>