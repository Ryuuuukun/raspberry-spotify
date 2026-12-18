<script setup lang="ts">
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {ScrollArea} from "@/components/ui/scroll-area";
import {SearchIcon} from '@lucide/vue';

import type {Track} from "@/types/track.ts";
import type {Playlist} from "@/types/playlists.ts";

import {search} from "@/api/axios.ts";
import {usePageable} from "@/composable/usePageable.ts";
import {onMounted, ref, watch} from "vue";

const props = defineProps<{ track: Track }>();

const query = ref('');
watch(() => query.value, () => playlists.refresh());

const playlists = usePageable<Playlist>(async pageable =>
    (await search.get('/api/search', {
        params: {
            q: query.value,
            type: 'PLAYLISTS',
            scope: 'OWN',

            page: pageable.page,
            size: pageable.size,
            sort: 'createdAt,desc'
        }
    })).data.playlists
);

onMounted(() => {
    playlists.more();
})
</script>

<template>
    <div class="w-full h-full">
        <InputGroup>
            <InputGroupAddon>
                <SearchIcon/>
            </InputGroupAddon>
            <InputGroupInput placeholder="Поиск"/>
        </InputGroup>
        <ScrollArea class="w-full max-h-50">
            <div>
                {{ playlists.items.value }}
            </div>
        </ScrollArea>
    </div>
</template>