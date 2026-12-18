<script setup lang="ts">
import {PlayIcon, ShuffleIcon, ShareIcon, Clock8Icon, EllipsisIcon, CirclePlusIcon} from '@lucide/vue';
import {DropdownMenu, DropdownMenuTrigger, DropdownMenuContent, DropdownMenuItem} from "@/components/ui/dropdown-menu";
import {Table, TableBody, TableCell, TableHead, TableHeader, TableRow} from "@/components/ui/table";
import {PageView} from '@/components/ui/page-view';
import {Button} from "@/components/ui/button";
import {Badge} from "@/components/ui/badge";

import AddingPlaylistsContext from "@/components/view/app/context/AddingPlaylistsContext.vue";
import PlaylistUpdatePanel from "@/components/view/app/playlist/PlaylistUpdatePanel.vue";
import Rotate from "@/components/view/app/effect/Rotate.vue";
import Avatar from "@/components/view/app/Avatar.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";

import {computed, onMounted, ref, watch} from "vue";
import {useRoute} from "vue-router";
import {cn} from "cn";
import {usePlaylist} from "@/api/services/playlist.ts";
import {usePlaylistCover} from "@/composable/usePlaylistCover.ts";

const canvas = ref<HTMLCanvasElement | null>(null);
const context = ref<CanvasRenderingContext2D | null>(null);

const playlistCover = usePlaylistCover();
const playlistService = usePlaylist();
const route = useRoute();

watch(() => route.params.id, async value => {
    if (value) {
        playlist.value = await playlistService.get(value as string);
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
    playlist.value = await playlistService.get(route.params.id as string);

    if (!canvas.value) return;
    context.value = canvas.value.getContext('2d');

    if (!context.value) return;
    playlistCover.set(canvas.value, context.value);
    playlistCover.launch();
});
</script>

<template>
     <PageView :show-arrows="false" :title="playlist?.title">
        <template #header>
            <Button size="icon-lg" class="rounded-full">
                <PlayIcon class="fill-black"/>
            </Button>
            <p class="text-xl font-bold">{{ playlist?.title ?? 'Неизвестный плейлист' }}</p>
        </template>
        <div
            :class="cn(
                '@container w-full p-5 flex gap-5 items-end relative',
                'bg-muted/50'
            )"
        >
            <canvas class="absolute w-full h-full top-0 left-0"/>
            <Rotate>
                <Cover
                    :src="playlist?.coverArt"
                    :class="cn(
                        'w-[20cqw] min-w-30 max-w-60 z-1',
                        'transition-scale duration-300 ease-in-out hover:scale-105 hover:shadow-2xl'
                    )"
                />
            </Rotate>
            <div class="space-y-5 z-1">
                <div class="space-y-2">
                    <p class="text-8xl font-black">{{ playlist?.title }}</p>
                    <p class="pl-1 text-muted-foreground">{{ playlist?.description }}</p>
                </div>
                <div class="flex items-center gap-2 pl-1">
                    <Avatar img-class="size-6"/>
                    <RouterLink :to="{ name: 'Profile' }">
                        <p class="font-bold text-foreground hover:underline">{{ playlist?.owner?.username }}</p>
                    </RouterLink>
                    <template v-if="playlist?.genres?.length !== 0">
                        &bull;
                    </template>
                    <div v-for="genre in playlist?.genres.slice(0, 3)">
                        <Badge variant="secondary">
                            {{ genre.name }}
                        </Badge>
                    </div>
                </div>
            </div>
        </div>

        <div class="bg-linear-to-b from-muted/25 to-muted/0">
            <div class="flex items-center gap-3 px-5 py-5">
                <Button class="size-14 rounded-full">
                    <PlayIcon class="size-[60%] translate-x-0.5 fill-black"/>
                </Button>
                <Button variant="ghost" size="icon-lg" class="size-12 rounded-full">
                    <ShuffleIcon class="size-[40%]"/>
                </Button>
                <Button variant="ghost" size="icon-lg" class="size-12 rounded-full" disabled>
                    <CirclePlusIcon class="size-[40%]"/>
                </Button>
                <Button variant="ghost" size="icon-lg" class="size-12 rounded-full" disabled>
                    <ShareIcon class="size-[40%]"/>
                </Button>
            </div>

            <div class="px-5" v-if="playlist">
                <PlaylistUpdatePanel v-model="playlist"/>
            </div>
        </div>

        <div class="p-5">
            <Table>
                <TableHeader class="after:content-[''] after:block after:h-3">
                    <TableRow class="hover:bg-transparent">
                        <TableHead class="w-10 text-center text-muted-foreground">
                            #
                        </TableHead>
                        <TableHead class="text-muted-foreground">
                            Название
                        </TableHead>
                        <TableHead class="w-10">

                        </TableHead>
                        <TableHead class="w-10 text-center text-muted-foreground">
                            <Clock8Icon class="size-4 mx-auto"/>
                        </TableHead>
                        <TableHead class="w-10">

                        </TableHead>
                    </TableRow>
                </TableHeader>
                <TableBody>
                    <TableRow v-for="(track, index) in tracks" class="group border-0">
                        <TableCell class="text-center first:rounded-l-xl">
                            <p class="font-medium text-muted-foreground group-hover:hidden">{{ (index + 1) }}</p>
                            <PlayIcon class="size-4 translate-x-1 fill-white hidden group-hover:block"/>
                        </TableCell>
                        <TableCell class="flex gap-2">
                            <Cover :src="track.coverArt" class="size-10 rounded-sm"/>
                            <div>
                                <p class="text-md font-medium">{{ track.title }}</p>
                                <RouterLink :to="{ name: 'Profile' }">
                                    <p class="text-sm text-muted-foreground hover:underline">{{ track.author.username }}</p>
                                </RouterLink>
                            </div>
                        </TableCell>
                        <TableHead>
                            <DropdownMenu>
                                <DropdownMenuTrigger>
                                    <Button
                                        variant="link"
                                        size="icon-sm"
                                        :class="cn(
                                                    'mx-auto text-muted-foreground',
                                                    'transition-opacity duration-150 opacity-0 group-hover:opacity-100'
                                                )"
                                    >
                                        <CirclePlusIcon/>
                                    </Button>
                                </DropdownMenuTrigger>
                                <DropdownMenuContent side="left" class="max-w-70 max-h-80 border-none">
                                    <AddingPlaylistsContext :track="track"/>
                                </DropdownMenuContent>
                            </DropdownMenu>
                        </TableHead>
                        <TableCell class="font-medium text-muted-foreground">
                            0:00
                        </TableCell>
                        <TableCell class="w-8 last:rounded-r-xl">
                            <DropdownMenu>
                                <DropdownMenuTrigger>
                                    <Button
                                        variant="link"
                                        size="icon-sm"
                                        :class="cn(
                                            'mx-auto text-muted-foreground',
                                            'transition-opacity duration-150 opacity-0 group-hover:opacity-100'
                                        )"
                                    >
                                        <EllipsisIcon/>
                                    </Button>
                                </DropdownMenuTrigger>
                                <DropdownMenuContent side="left" class="border-none">
                                    <DropdownMenuItem variant="destructive">Удалить из этого плейлиста</DropdownMenuItem>
                                </DropdownMenuContent>
                            </DropdownMenu>
                        </TableCell>
                    </TableRow>
                </TableBody>
            </Table>
        </div>
    </PageView>
</template>
