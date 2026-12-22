<script setup lang="ts">
import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import Avatar from "@/components/view/app/Avatar.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {LibraryItem} from "@/types/library.ts";

import {usePlayerStore} from "@/stores/player.ts";

import {computed} from "vue";
import {cn} from "cn";
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";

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
</script>

<template>
    <Tooltip>
        <TooltipTrigger as-child>
            <div
                :class="cn(
                    'group relative w-full aspect-square rounded-lg hover:bg-accent/50 cursor-pointer p-2',
                    'transition-[padding] duration-150 ease-in-out',
                )"
                @dblclick.stop="onPlay"
            >
                <template v-if="item.type === 'PLAYLIST'">
                    <Cover class="rounded-sm" :src="item.object.coverUrl" :class="cn(
                        'transition-filter duration-200',
                        (playing) && 'brightness-35'
                    )"/>
                    <PlayingIndicator :playing="playing" :size="26" :class="cn(
                        'absolute z-10 top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%] opacity-0',
                        'transition-opacity duration-200 group-hover/cover:opacity-0',
                        (playing) && 'opacity-100'
                    )"/>
                </template>
                <template v-else>
                    <Avatar :src="item.object.avatarUrl"/>
                </template>
            </div>
        </TooltipTrigger>
        <TooltipContent side="right" :side-offset="8" class="bg-muted/50 backdrop-blur-2xl shadow-2xl">
            <p class="text-base font-semibold text-foreground" :class="cn(current && 'text-primary')">{{ title }}</p>
            <p class="text-sm text-foreground/50">
                {{ item.type === 'PLAYLIST' ? 'Плейлист' : 'Исполнитель' }}
                <template v-if="item.type === 'PLAYLIST'">
                    &bull; {{ item.object.owner.displayName ?? item.object.owner.username }}
                </template>
            </p>
        </TooltipContent>
    </Tooltip>
</template>