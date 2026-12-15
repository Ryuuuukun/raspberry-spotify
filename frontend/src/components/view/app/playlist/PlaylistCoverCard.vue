<script setup lang="ts">
import {Tooltip, TooltipContent, TooltipTrigger} from '@/components/ui/tooltip';
import {Music2Icon} from '@lucide/vue';

import type {Playlist} from "@/types/playlists.ts";

import Cover from "@/components/view/app/Cover.vue";
import {useRoute} from "vue-router";
import {computed} from "vue";
import {cn} from "cn";

const props = defineProps<{
    item: Playlist
}>();

const route = useRoute();
const selected = computed(() => route.name === 'Playlist' && route.params.id === props.item.id);
</script>

<template>
    <Tooltip :delay-duration="100">
        <TooltipTrigger as-child>
            <div class="w-full aspect-square rounded-lg hover:bg-accent/50 cursor-pointer"
                :class="cn(
                    'w-full aspect-square rounded-lg hover:bg-accent/50 cursor-pointer',
                    'transition-[padding] duration-150 ease-in-out',
                    (selected ? 'p-1 shadow-2xl' : 'p-2')
                )"
            >
                <Cover class="rounded-sm" :src="item.coverArt">
                    <template #icon>
                        <Music2Icon class="size-[40%] opacity-40"/>
                    </template>
                </Cover>
            </div>
        </TooltipTrigger>
        <TooltipContent side="right" :side-offset="8" class="bg-muted/50 backdrop-blur-2xl shadow-2xl">
            <p class="font-semibold text-base text-foreground">{{ item.title }}</p>
            <p class="font-normal text-base text-muted-foreground">{{ item.owner?.displayName || item.owner?.username }}</p>
        </TooltipContent>
    </Tooltip>
</template>
