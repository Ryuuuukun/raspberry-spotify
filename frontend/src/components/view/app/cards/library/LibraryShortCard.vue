<script setup lang="ts">
import {PinIcon} from '@lucide/vue';

import type {LibraryItem} from "@/types/library.ts";

import {usePlayerStore} from "@/stores/player.ts";

import {computed} from "vue";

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
    <button class="w-full px-2 py-1 flex items-center gap-2 cursor-pointer rounded-lg hover:bg-muted/40 pr-4" @dblclick.stop="onPlay">
        <p class="shrink-0 font-medium" :class="{ 'text-primary': playing }">{{ title }}</p>
        <p class="shrink-0 font-normal text-muted-foreground">&bull; {{ item.type === 'PLAYLIST' ? 'Плейлист' : 'Исполнитель' }}</p>
        <p class="flex-1 text-right text-sm text-foreground/50">{{ onFormatDate(item.addedAt) }}</p>
        <PinIcon v-if="item.pined" class="size-4 fill-primary stroke-primary"/>
    </button>
</template>