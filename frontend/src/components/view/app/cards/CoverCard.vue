<script setup lang="ts">
import {Tooltip, TooltipContent, TooltipTrigger} from "@/components/ui/tooltip";
import {Music2Icon} from "@lucide/vue";

import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {User} from "@/types/user.ts";
import type {Track} from "@/types/track.ts";
import type {Playlist} from "@/types/playlist.ts";

import {usePlayerStore} from "@/stores/player.ts";
import {computed} from "vue";
import {cn} from "cn";
import {useRoute} from "vue-router";

const player = usePlayerStore();
const route = useRoute();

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

const cover = computed(() =>
    props.type === 'track' ? props.track?.coverUrl : props.playlist?.coverUrl);
const author = computed<User | undefined>(() =>
    props.type === 'track' ? props.track?.author : props.playlist?.owner);
const title  = computed(() =>
    props.type === 'track' ? props.track?.title : props.playlist?.title);

const opened = computed(() =>
    route.name === 'Playlist' && route.params.id === props.playlist?.id);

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
    <Tooltip :delay-duration="100">
        <TooltipTrigger as-child>
            <div
                :class="cn(
                    'group relative w-full aspect-square rounded-lg hover:bg-accent/50 cursor-pointer p-2',
                    'transition-[padding] duration-150 ease-in-out',
                    (opened) && 'p-1'
                )"
                @dblclick.stop="onPlay"
            >
                <Cover class="rounded-sm" :src="cover" :class="cn(
                    'transition-filter duration-200',
                    (playing) && 'brightness-35'
                )">
                    <template #icon>
                        <Music2Icon class="size-[40%] opacity-40"/>
                    </template>
                </Cover>
                <PlayingIndicator :playing="playing" :class="cn(
                    'absolute z-10 top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%] opacity-0',
                    'transition-opacity duration-200 group-hover/cover:opacity-0',
                    (playing) && 'opacity-100'
                )"/>
            </div>
        </TooltipTrigger>
        <TooltipContent side="right" :side-offset="8" class="bg-muted/50 backdrop-blur-2xl shadow-2xl">
            <p class="font-semibold text-base text-foreground" :class="{ 'text-primary': current }">{{ title }}</p>
            <p class="text-sm text-muted-foreground">Плейлист &bull; {{ author?.username }}</p>
        </TooltipContent>
    </Tooltip>
</template>
