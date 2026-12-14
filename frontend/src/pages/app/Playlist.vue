<script setup lang="ts" xmlns:Cover="http://www.w3.org/1999/html">
import {PlusIcon, PenIcon, PlayIcon, ShuffleIcon, EyeOffIcon, SparklesIcon, ShareIcon, Clock8Icon, EllipsisIcon, CirclePlusIcon} from '@lucide/vue';
import {Table, TableBody, TableCell, TableHead, TableHeader, TableRow} from "@/components/ui/table";
import {DropdownMenu, DropdownMenuTrigger, DropdownMenuContent, DropdownMenuItem} from "@/components/ui/dropdown-menu";
import {PageView} from '@/components/ui/page-view';
import {Button} from "@/components/ui/button";

import Avatar from "@/components/view/app/Avatar.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {Playlist, PlaylistUpdate} from "@/types/playlists.ts";
// import type {Track} from "@/types/track.ts";

import {onMounted, ref, watch} from "vue";
import {useRoute} from "vue-router";
import {cn} from "cn";
import {usePlaylist} from "@/api/services/playlist.ts";
import {usePlaylistCover} from "@/composable/usePlaylistCover.ts";
import {useRotate} from "@/composable/useRotate.ts";

const canvas = ref<HTMLCanvasElement | null>(null);
const context = ref<CanvasRenderingContext2D | null>(null);

const playlistCover = usePlaylistCover();
const playlistService = usePlaylist();
const route = useRoute();

const rotate = useRotate();
const cover = ref<HTMLElement | null>(null);

watch(() => route.params.id, async value => {
    if (value) {
        playlist.value = await playlistService.get(value as string);
    }
});

const playlist = ref<Playlist | null>(null);
// const tracks = computed<Track[]>(() => {
//     if (!playlist.value) return [];
//
//     return [...playlist.value.tracks]
//         .sort((a, b) => a.position - b.position)
//         .map(item => item.track);
// });

onMounted(async () => {
    playlist.value = await playlistService.get(route.params.id as string);

    if (!cover.value) return;
    rotate.set(cover.value);

    if (!canvas.value) return;
    context.value = canvas.value.getContext('2d');

    if (!context.value) return;
    playlistCover.set(canvas.value, context.value);
    playlistCover.launch();
});

async function onUpdatePlaylist(request: (playlist: Playlist) => PlaylistUpdate) {
    if (playlist.value) {
        try {
            playlist.value = await playlistService.update(playlist.value.id, request(playlist.value));
        } catch (e) {
            console.error(e);
        }
    }
}

const onUpdateVisibility = () =>
    onUpdatePlaylist(playlist => ({
        visibility: playlist.visibility === 'public' ? 'private' : 'public',
    }));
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
            <div ref="cover">
                <Cover
                    :src="playlist?.coverArt"
                    :class="cn(
                        'w-[20cqw] min-w-30 max-w-60 z-1',
                        'transition-scale duration-300 ease-in-out hover:scale-105 hover:shadow-2xl'
                    )"
                />
            </div>
            <div class="space-y-5 z-1">
                <p class="text-8xl font-black">{{ playlist?.title }}</p>
                <div class="flex items-center gap-2">
                    <Avatar img-class="size-6"/>
                    <RouterLink :to="{ name: 'Profile' }">
                        <p class="font-bold text-foreground hover:underline">{{ playlist?.owner?.username }}</p>
                    </RouterLink>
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
                <Button variant="ghost" size="icon-lg" class="size-12 rounded-full">
                    <ShareIcon class="size-[40%]"/>
                </Button>
            </div>

            <div class="flex gap-2 px-5">
                <Button
                    variant="secondary"
                    :class="cn(
                        'rounded-full',
                        (playlist?.visibility === 'public' ? 'bg-blue-600 hover:bg-blue-700' : '')
                    )"
                    @click="onUpdateVisibility"
                >
                    <template v-if="playlist?.visibility === 'public'">
                        <SparklesIcon/> Публичный
                    </template>
                    <template v-else>
                        <EyeOffIcon/> Скрытый
                    </template>
                </Button>
                <Button :disabled="!playlist" variant="secondary" class="rounded-full">
                    <PlusIcon/>
                    <p>Добавить</p>
                </Button>
                <Button :disabled="!playlist" variant="secondary" class="rounded-full">
                    <PenIcon/>
                    <p>Название и сведения</p>
                </Button>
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
                        <TableHead class="text-muted-foreground">
                            Дата добавления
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
                    <TableRow v-for="n in 10" class="group border-0">
                        <TableCell class="text-center first:rounded-l-xl">
                            <p class="font-medium text-muted-foreground group-hover:hidden">{{ n }}</p>
                            <PlayIcon class="size-4 translate-x-1 fill-white hidden group-hover:block"/>
                        </TableCell>
                        <TableCell class="flex gap-2">
                            <Cover class="size-10 rounded-sm"/>
                            <div>
                                <p class="text-md font-medium">Pandemonium</p>
                                <RouterLink :to="{ name: 'Profile' }">
                                    <p class="text-sm text-muted-foreground hover:underline">Author</p>
                                </RouterLink>
                            </div>
                        </TableCell>
                        <TableCell>

                        </TableCell>
                        <TableHead>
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
