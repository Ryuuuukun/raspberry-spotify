<script setup lang="ts">
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {DropdownMenuItem} from "@/components/ui/dropdown-menu";
import {ScrollArea} from "@/components/ui/scroll-area";
import {SearchIcon} from '@lucide/vue';

import type {Track} from "@/types/track.ts";
import type {Playlist} from "@/types/playlists.ts";

import {onMounted, ref, watch} from "vue";
import {usePageable} from "@/composable/usePageable.ts";
import {usePlaylist} from "@/api/services/playlist.ts";
import {search} from "@/api/axios.ts";

const props = defineProps<{ track: Track }>();
const service = usePlaylist();

const query = ref('');
watch(() => query.value, async () => await playlists.refresh());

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
});

async function onAdd(playlist: Playlist) {
    await service.addTracks(playlist.id, {
        tracks: [props.track.id]
    });
}
</script>

<template>
    <div class="flex flex-col w-full h-full p-1">
        <InputGroup>
            <InputGroupAddon>
                <SearchIcon/>
            </InputGroupAddon>
            <InputGroupInput v-model="query" placeholder="Поиск"/>
        </InputGroup>
        <ScrollArea class="w-full min-h-0 max-h-50">
            <div class="py-1">
                <DropdownMenuItem v-for="item in playlists.items.value" :key="item.id" @click="onAdd(item)">
                    <p>{{ item.title }}</p>
                </DropdownMenuItem>
            </div>
        </ScrollArea>
    </div>
</template>