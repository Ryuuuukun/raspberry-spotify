<script setup lang="ts">
import {PlusIcon, PenIcon, PlayIcon, ShuffleIcon, EllipsisIcon} from '@lucide/vue';
import {PageView} from '@/components/ui/page-view';
import {Skeleton} from "@/components/ui/skeleton";
import {Button} from "@/components/ui/button";

import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";

import {computed, onMounted, ref, watch} from "vue";
import {usePlaylist} from "@/api/services/playlist.ts";
import {useRoute} from "vue-router";

const service = usePlaylist();
const route = useRoute();

watch(() => route.params.id, async value => {
    if (value) {
        playlist.value = await service.get(value as string);
    }
});

const playlist = ref<Playlist | null>(null);
const tracks = computed<Track[]>(() => {
    if (!playlist.value) return [];

    return [...playlist.value.tracks]
        .sort((a, b) => a.position - b.position)
        .map(item => item.track);
});

onMounted(async () => {
    playlist.value = await service.get(route.params.id as string);
});
</script>

<template>
    <PageView :show-arrows="false" :title="playlist?.title">
        <div class="@container w-full p-5 flex gap-5 items-end bg-muted/15">
            <Skeleton class="w-[20cqw] min-w-30 max-w-50 aspect-square"/>
            <div class="space-y-5 py-2">
                <p class="text-5xl font-black">{{ playlist?.title }}</p>
                <RouterLink :to="{ name: 'Profile', params: { id: playlist?.owner.id } }" class="w-fit flex items-center">
                    <Skeleton class="size-6 rounded-full"/>
                    <Button variant="link" class="px-2">
                        <p class="font-bold">{{ playlist?.owner.username }}</p>
                    </Button>
                </RouterLink>
            </div>
        </div>
        <div class="flex items-center gap-2 px-5 py-5">
            <Button class="size-12 rounded-full">
                <PlayIcon class="fill-black"/>
            </Button>
            <Button variant="ghost" size="icon-lg" class="rounded-full">
                <ShuffleIcon/>
            </Button>
            <Button variant="ghost" size="icon-lg" class="rounded-full">
                <EllipsisIcon/>
            </Button>
        </div>
        <div class="flex gap-2 px-5 py-2">
            <Button :disabled="!playlist" variant="secondary" class="rounded-full">
                <PlusIcon/>
                <p>Добавить</p>
            </Button>
            <Button :disabled="!playlist" variant="secondary" class="rounded-full">
                <PenIcon/>
                <p>Название и сведения</p>
            </Button>
        </div>
        <div v-for="track in tracks">
            <div class="grid grid-cols-3">
                <p>{{ track.title }}</p>
            </div>
        </div>
        <div v-for="_ in 25" class="size-10">

        </div>
    </PageView>
    <!-- <ScrollArea class="@container w-full h-full">

        <div class="w-full flex items-end space-x-5 p-10">
            <div class="z-10">
                <Skeleton class="w-[20cqw] min-w-30 max-w-56 aspect-square"/>
            </div>
            <div class="z-10">
                <p class="text-muted-foreground text-sm">
                    {{
                        playlist.visibility ? 'Открытый плейлист' : 'Закрытый плейлист'
                    }}
                </p>
                <p class="font-black text-4xl sm:text-4xl md:text-6xl lg:text-6xl xl:text-8xl">{{ playlist.title }}</p>
                <div class="flex items-center space-x-1 text-sm font-medium">
                    <Avatar class="size-6">
                        <AvatarFallback><UserIcon class="size-4"/></AvatarFallback>
                    </Avatar>
                    <Button variant="link" class="p-0">
                        <p class="font-bold">{{ playlist.owner?.displayName || playlist.owner?.username }}</p>
                    </Button>
                </div>
            </div>
        </div>

        <div class="flex flex-col px-10 py-5 pt-0 space-y-5">
            <div class="flex items-center space-x-2">
                <Button variant="default" class="size-14 rounded-full">
                    <PlayIcon fill class="size-4"/>
                </Button>
                <Button variant="ghost" size="icon-lg" class="rounded-full">
                    <ShuffleIcon/>
                </Button>
                <Button variant="ghost" size="icon-lg" class="rounded-full">
                    <EllipsisIcon/>
                </Button>
            </div>
            <div class="flex space-x-2">
                <Button variant="secondary" class="rounded-full">
                    <PlusIcon/>
                    <p>Добавить</p>
                </Button>
                <UpdatePlaylistDialog :item="playlist">
                    <Button variant="secondary" class="rounded-full">
                        <PenIcon/>
                        <p>Название и сведения</p>
                    </Button>
                </UpdatePlaylistDialog>
            </div>
        </div>

        <div class="px-10">
            <div v-for="n in 20" class="w-full h-10"></div>
        </div>

        <div class="w-full h-20">

        </div>
    </ScrollArea> -->
</template>
