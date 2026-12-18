<script setup lang="ts">
import {SearchIcon, CirclePlusIcon, CircleCheckIcon} from "@lucide/vue";
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import Cover from "@/components/view/app/Cover.vue";
import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";

import type {Track} from "@/types/track.ts";
import type {Playlist} from "@/types/playlists.ts";

import {usePageable} from "@/composable/usePageable.ts";
import {usePlaylist} from "@/api/services/playlist.ts";

import {onMounted, ref, watch} from "vue";
import {search} from "@/api/axios.ts";
import {cn} from "cn";

const service = usePlaylist();
const model = defineModel<Playlist>({
    required: true
});

const scope = ref<'ALL' | 'OWN'>('OWN');
const query = ref<string>('');

watch(() => scope.value, () => tracks.refresh());
watch(() => query.value, () => tracks.refresh());

const tracks = usePageable<Track>(
    async pageable =>
        (await search.get('/api/search', {
            params: {
                q: query.value,
                type: 'TRACKS',
                scope: scope.value,

                page: pageable.page,
                size: pageable.size,
                sort: 'createdAt,desc',
            }
        })).data.tracks
);

onMounted(() => {
    tracks.more();
});

async function onAddTrack(track: Track) {
    model.value = (await service.addTracks(model.value.id, {
        tracks: [track.id]
    }));
}

async function onRemoveTrack(track: Track) {
    model.value = (await service.removeTracks(model.value.id, {
        tracks: [track.id]
    }));
}


</script>

<template>
    <div class="flex h-full min-h-0 flex-1 flex-col gap-3">
        <div class="px-5">
            <InputGroup class="rounded-full">
                <InputGroupAddon>
                    <SearchIcon/>
                </InputGroupAddon>
                <InputGroupInput v-model="query" placeholder="Поиск"/>
            </InputGroup>
        </div>
        <div class="flex gap-2 px-5">
            <Button
                class="rounded-full"
                :variant="scope === 'OWN' ? 'default' : 'secondary'"
                @click="scope = 'OWN'"
            >
                Мои композиции
            </Button>
            <Button
                class="rounded-full"
                :variant="scope === 'ALL' ? 'default' : 'secondary'"
                @click="scope = 'ALL'"
            >
                Все композиции
            </Button>
        </div>
        <ScrollArea class="w-full min-h-0 flex-1" @update="tracks.more">
            <AnimateGroup class="relative w-full min-w-0 px-3">
                <div
                    v-for="track in tracks.items.value"
                    :key="track.id"
                    :class="cn(
                        'group flex w-full min-w-0 gap-2 p-1 pr-3 items-center',
                        'rounded-lg hover:bg-muted/50'
                    )"
                >
                    <Cover :src="track.coverArt" class="size-14 shrink-0 rounded-sm"/>

                    <div class="min-w-0 flex-1">
                        <p class="text-md font-medium text-foreground truncate">
                            {{ track.title }}
                        </p>
                        <RouterLink :to="{ name: 'Profile', params: { id: track.author.username } }"
                                    class="text-sm text-muted-foreground truncate w-fit hover:underline"
                        >
                            {{ track.author.username }}
                        </RouterLink>
                    </div>

                    <Transition
                        mode="out-in"
                        enter-active-class="transition duration-150 ease-out"
                        enter-from-class="opacity-0 scale-95"
                        enter-to-class="opacity-100 scale-100"
                        leave-active-class="transition duration-150 ease-in"
                        leave-from-class="opacity-100 scale-100"
                        leave-to-class="opacity-0 scale-95"
                    >
                        <Button
                            v-if="!model.tracks.map(e => e.track.id).includes(track.id)"
                            variant="ghost"
                            size="icon-sm"
                            class="rounded-full"
                            @click="onAddTrack(track)"
                        >
                            <CirclePlusIcon/>
                        </Button>

                        <Button
                            v-else
                            variant="ghost"
                            size="icon-sm"
                            class="rounded-full"
                            @click="onRemoveTrack(track)"
                        >
                            <CircleCheckIcon class="fill-primary stroke-background"/>
                        </Button>
                    </Transition>
                </div>
            </AnimateGroup>
        </ScrollArea>
    </div>
</template>