<script setup lang="ts">
import {Music2Icon} from '@lucide/vue';

import type {Playlist} from "@/types/playlists.ts";
import Cover from "@/components/view/app/Cover.vue";

const props = defineProps<{
    item: Playlist
}>();
</script>

<template>
    <div class="group w-full h-18 flex space-x-2 items-center p-2 rounded-lg hover:bg-muted/40">
        <Cover class="h-full rounded-sm" :src="item.coverArt">
            <template #icon>
                <Music2Icon class="size-[40%] opacity-40"/>
            </template>
        </Cover>
        <div>
            <p class="font-medium text-foreground">{{ item.title }}</p>
            <p class="font-normal text-sm text-muted-foreground">{{ item.owner.displayName || item.owner.username }}</p>
        </div>
    </div>
</template>
