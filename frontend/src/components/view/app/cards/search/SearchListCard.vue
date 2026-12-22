<script setup lang="ts">
import {PauseIcon, PlayIcon} from "@lucide/vue";
import {Badge} from "@/components/ui/badge";

import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import Cover from "@/components/view/app/Cover.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import type {Track} from "@/types/track.ts";
import type {Playlist} from "@/types/playlist.ts";
import type {User} from "@/types/user.ts";

type SearchItem =
    { type: 'track', value: Track }       |
    { type: 'playlist', value: Playlist } |
    { type: 'user', value: User };

import {usePlayerStore} from "@/stores/player.ts";

import {computed} from "vue";
import {cn} from "cn";


const props = defineProps<{
    item: SearchItem;
}>();

const player = usePlayerStore();

const title = computed(() => {
    if (props.item.type === 'track' || props.item.type === 'playlist') {
        return props.item.value.title;
    } else {
        return props.item.value.displayName ?? props.item.value.username;
    }
});

const description = computed(() => {
    if (props.item.type === 'track' || props.item.type === 'playlist') {
        const user = props.item.type === 'playlist' ? props.item.value.owner : props.item.value.author;
        return user.displayName ?? user.username;
    }
});

const type = computed(() => {
    if (props.item.type === 'playlist') {
        return 'Плейлист';
    } else if (props.item.type === 'track') {
        return 'Композиция';
    } else {
        return 'Исполнитель'
    }
});

const current = computed(() => Boolean(props.item.type === 'track' ?
    player.current && player.current.id === props.item.value.id :
    player.playlist && player.playlist.id === props.item.value.id));

const playing = computed(() =>
    Boolean(current.value && player.playing));

const routerto = computed(() => {
     if (props.item.type === 'playlist') {
         return 'Playlist';
     } else if (props.item.type === 'track') {
        return 'Track';
     } else {
         return 'Profile';
     }
});

function onPlay() {
    if (current.value) {
        player.toggle();
    } else {
        if (props.item.type === 'playlist') {
            player.playPlaylist(props.item.value);
        } else if (props.item.type === 'track') {
            player.playTrack(props.item.value);
        }
    }
}
</script>

<template>
    <RouterLink :to="{ name: routerto, params: { id: item.value.id } }" class="block w-full">
        <div class="group w-full rounded-2xl flex p-1 pr-3 gap-2 items-center cursor-pointer hover:bg-muted/50">
            <div class="group/cover cursor-pointer relative shrink-0" @click.prevent="onPlay">
                <template v-if="item.type !== 'user'">
                    <Cover :src="item.type === 'track' ? item.value.coverArt : item.value.coverUrl" :class="cn(
                        'size-14 shadow-2xl',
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
                </template>
                <template v-else>
                    <Avatar :src="item.value.avatarUrl" class="size-14"/>
                </template>
            </div>
            <div class="flex-1">
                <p class="text-base font-semibold text-foreground" :class="cn(current && 'text-primary')">{{ title }}</p>
                <p v-if="description" class="text-sm text-foreground/50 w-fit hover:underline">{{ description }}</p>
            </div>
            <Badge variant="secondary">
                {{ type }}
            </Badge>
        </div>
    </RouterLink>
</template>
