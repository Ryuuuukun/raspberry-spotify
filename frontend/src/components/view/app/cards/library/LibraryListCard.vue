<script setup lang="ts">
import {PauseIcon, PlayIcon, PinIcon} from "@lucide/vue";

import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import Avatar from "@/components/view/app/Avatar.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {LibraryItem} from "@/types/library.ts";

import {usePlayerStore} from "@/stores/player.ts";

import {computed} from "vue";
import {cn} from "cn";

const props = defineProps<{
    item: LibraryItem
}>();

const player = usePlayerStore();

const title = computed(() => props.item.type === 'PLAYLIST' ?
    props.item.object.title : (props.item.object.displayName ?? props.item.object.username));

const current = computed(() =>
    Boolean(props.item.type === 'PLAYLIST' &&
        player.playlist && player.playlist.id === props.item.object.id));
const playing = computed(() =>
    Boolean(current.value && player.playing));

function onPlay() {
    if (current.value) {
        player.toggle();
    } else if (props.item.type === 'PLAYLIST') {
        player.playPlaylist(props.item.object);
    }
}

function onFormatDate(date: string) {
    return new Date(date).toLocaleDateString('ru-RU', {
        day:      'numeric',
        month:    'long',
        year:     'numeric',
        timeZone: 'Europe/Moscow'
    });
}
</script>

<template>
    <button class="group w-full rounded-2xl flex p-1 gap-2 items-center cursor-pointer hover:bg-muted/50" @dblclick.stop="onPlay">
        <button data-vaul-no-drag class="group/cover cursor-pointer relative shrink-0" @click.stop="onPlay">
            <template v-if="item.type === 'PLAYLIST'">
                <Cover :src="item.object.coverUrl" :class="cn(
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
                <Avatar :src="item.object.avatarUrl" class="size-14"/>
            </template>
        </button>
        <div class="w-full text-left">
            <p class="font-medium" :class="cn(current && 'text-primary')">{{ title }}</p>
            <p class="text-sm text-foreground/50">
                {{ item.type === 'PLAYLIST' ? 'Плейлист' : 'Исполнитель' }}
                <template v-if="item.type === 'PLAYLIST'">
                    &bull; {{ item.object.owner.displayName ?? item.object.owner.username }}
                </template>
            </p>
        </div>
        <div class="shrink-0 gap-4 justify-end items-center flex text-right pr-5">
            <p class="text-sm shrink-0 text-foreground/50">{{ onFormatDate(item.addedAt) }}</p>
            <PinIcon v-if="item.pined" class="size-4 fill-primary stroke-primary"/>
        </div>
    </button>
</template>
