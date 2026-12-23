<script setup lang="ts">
import {
    TrashIcon,
    CircleDotIcon,
    PlayIcon,
    ShareIcon,
    Clock8Icon,
    EllipsisIcon,
    CirclePlusIcon,
    PauseIcon,
    PenIcon,
    PlusIcon,
    EyeOffIcon,
    SparklesIcon,
    CheckIcon
} from '@lucide/vue';
import {DropdownMenu, DropdownMenuTrigger, DropdownMenuContent, DropdownMenuItem} from "@/components/ui/dropdown-menu";
import {Drawer, DrawerContent, DrawerFooter, DrawerHeader, DrawerTitle} from "@/components/ui/drawer";
import {Table, TableBody, TableCell, TableHead, TableHeader, TableRow} from "@/components/ui/table";
import {Dialog, DialogContent, DialogHeader, DialogTitle} from "@/components/ui/dialog";
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";
import {PageView} from '@/components/ui/page-view';
import {Button} from "@/components/ui/button";
import {Badge} from "@/components/ui/badge";

import AddingPlaylistsContext from "@/components/view/app/context/AddingPlaylistsContext.vue";
import PlaylistAddTracks from "@/components/view/app/dialog/PlaylistAddTracks.vue";
import PlayingIndicator from "@/components/view/app/PlayingIndicator.vue";
import PlaylistEdit from "@/components/view/app/dialog/PlaylistEdit.vue";
import Rotate from "@/components/view/app/effect/Rotate.vue";
import Avatar from "@/components/view/app/Avatar.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {Playlist} from "@/types/playlist.ts";
import type {Track} from "@/types/track.ts";
import type {User} from "@/types/user.ts";

import {usePlayerStore} from "@/stores/player.ts";
import {usePlaylist} from "@/api/services/playlist.ts";
import {useUser} from "@/api/services/users.ts";

import {computed, onMounted, onUnmounted, ref, watch} from "vue";
import {getPaletteSync} from "colorthief";
import {useRoute} from "vue-router";
import {cn} from "cn";
import {client} from "@/api/axios.ts";
import {useSynced} from "@/composable/useSynced.ts";
import {Empty, EmptyContent, EmptyDescription, EmptyHeader, EmptyMedia, EmptyTitle} from "@/components/ui/empty";

const playlistService = usePlaylist();
const userService = useUser();
const route = useRoute();

const player = usePlayerStore();

const current = computed(() =>
    Boolean(player.playlist?.id && player.playlist.id === playlist.value?.id));

const playlist = ref<Playlist | null>(null);
const tracks = computed<(Track & { addedAt: string })[]>(() => {
    if (!playlist.value) return [];

    return [...playlist.value.tracks]
        .sort((a, b) => a.position - b.position)
        .map(item => ({...item.track, addedAt: item.addedAt }));
});

const color = ref<string | undefined>(undefined);

const user = ref<User | null>(null);
const my = computed<boolean>(() =>
    Boolean(user.value && playlist.value && playlist.value.owner.id === user.value.id));

const added = ref(false);

const editing = ref(false);
const adding = ref(false);

let synchronize: any = null;

watch(() => route.params.id, async () => await onUpdatePage());

watch(() => playlist.value, async value => {
    if (value && value.coverUrl) {
        await onExtractColors(value.coverUrl);
    }
});

onMounted(async () => {
    user.value = await userService.getMe();
    await onUpdatePage();
});

onUnmounted(() => {
    if (synchronize) synchronize.stop();
});

async function onUpdatePage() {
    playlist.value = await playlistService.get(route.params.id as string);
    await onCheckAdded();

    if (synchronize) synchronize.stop();
    synchronize = useSynced<Playlist | null>({
        destination: `/queue/playlist/${route.params.id}`,
        target: playlist,
        enabled: false,
        debounceMs: 150,
        update: async () => await playlistService.get(route.params.id as string)
    });
    synchronize.start();
}

async function onCheckAdded() {
    try {
        if (playlist.value) {
            added.value = (await client.get(`/api/library/${playlist.value.id}`)).data;
        }
    } catch (e) {
        added.value = false;
    }
}

async function onChangeAdded() {
    if (playlist.value && !my.value) {
        if (added.value) {
            await client.delete(`/api/library/playlist/${playlist.value.id}`);
            added.value = false;
        } else {
            await client.post(`/api/library/playlist/${playlist.value.id}`);
            added.value = true;
        }
    }
}

async function onDeleteFrom(track: Track) {
    if (playlist.value && my.value) {
        await playlistService.removeTracks(playlist.value.id, {
            tracks: [track.id]
        });
        await onUpdatePage();
    }
}

function onPlayPlaylist() {
    if (playlist.value) {
        if (current.value) {
            player.toggle();
        } else {
            player.playPlaylist(playlist.value);
        }
    }
}

function onPlayTrack(track: Track) {
    if (playlist.value) {
        if (current.value) {
            player.current?.id === track.id ? player.toggle() : player.play(track.id);
        } else {
            player.playPlaylist(playlist.value, track.id);
        }
    }
}

async function onChangePrivacy() {
    if (playlist.value && my.value) {
        playlist.value = await playlistService.update(playlist.value.id, {
            visibility: playlist.value.visibility === 'public' ? 'private' : 'public',
        });
    }
}

function toFormatTime(seconds: number) {
    if (!seconds || Number.isNaN(seconds)) return '0:00';

    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = Math.floor(seconds % 60);

    return `${minutes}:${String(remainingSeconds).padStart(2, '0')}`;
}

function onFormatDate(date: string) {
    return new Date(date).toLocaleDateString('ru-RU', {
        day:      'numeric',
        month:    'long',
        year:     'numeric',
        timeZone: 'Europe/Moscow'
    });
}

async function onExtractColors(url: string) {
    try {
        const img = new Image();
        img.crossOrigin = 'Anonymous';
        img.src = url;
        await img.decode();

        const palette = getPaletteSync(img, {colorCount: 10});
        if (!palette || palette.length === 0) return;

        const candidates = palette.map(c => ({
            colorObj: c,
            ...c.hsl()
        }));

        const validBrightness = candidates.filter(c => c.l >= 35 && c.l <= 85);

        validBrightness.sort((a, b) => b.s - a.s);

        const selected = validBrightness[0];

        if (!selected) {
            candidates.sort((a, b) => b.s - a.s);
            const best = candidates[0];
            color.value = `hsl(${Math.round(best.h)}, ${Math.round(best.s)}%, 45%)`;
            return;
        }

        color.value = selected.colorObj.css('rgb');
    } catch (e) {
        console.error(e);
    }
}
</script>

<template>
    <PageView :title="playlist?.title">
        <template #header>
            <Button size="icon-lg" class="rounded-full">
                <PlayIcon class="fill-black"/>
            </Button>
            <p class="text-xl font-bold">{{ playlist?.title ?? 'Неизвестный плейлист' }}</p>
        </template>
        <div
            class="@container relative flex items-end p-5 gap-5 w-full bg-(--bg-color)/25 transition-colors"
            :style="{ '--bg-color': color ?? 'var(--muted)' }"
        >
            <Rotate>
                <Cover
                    :src="playlist?.coverUrl"
                    :class="cn(
                        'w-[20cqw] min-w-30 max-w-60 z-1',
                        'transition-scale duration-300 ease-in-out hover:scale-105 hover:shadow-2xl'
                    )"
                />
            </Rotate>
            <div class="space-y-5 z-1">
                <div class="space-y-2">
                    <p class="text-sm text-foreground/50">Плейлист</p>
                    <p class="lg:text-8xl md:text-6xl text-4xl font-black">{{ playlist?.title }}</p>
                    <p class="text-sm text-muted-foreground">{{ playlist?.description }}</p>
                </div>
                <div class="flex items-center gap-2 pl-1">
                    <Avatar :src="playlist?.owner.avatarUrl" class="size-6"/>
                    <RouterLink :to="{ name: 'Profile', params: { id: playlist?.owner.id } }"
                                class="font-bold text-foreground hover:underline">
                        {{ playlist?.owner?.displayName ?? playlist?.owner?.username }}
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
            <div :class="cn(
                'absolute w-full h-80 left-0 top-full pointer-events-none transition-[--bg-color]',
                'bg-linear-to-b from-(--bg-color)/15 to-(--bg-color)/0'
            )" :style="{ '--bg-color': color || 'var(--muted)' }"/>
        </div>

        <div class="flex items-center gap-3 px-5 py-5">
            <Tooltip :delay-duration="500">
                <TooltipTrigger>
                    <Button
                        class="size-14 rounded-full"
                        :disabled="!playlist || !tracks.length"
                        @click="onPlayPlaylist"
                    >
                        <PlayIcon v-if="!current || !player.playing" class="size-[60%] translate-x-px fill-black"/>
                        <PauseIcon v-else class="size-[60%]  fill-black"/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="top" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    {{ current && player.playing ? 'Пауза' : 'Слушать' }}
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        v-if="!my"
                        variant="secondary"
                        size="icon"
                        class="rounded-full"
                        :class="cn(added && 'bg-primary hover:bg-green-700')"
                        @click="onChangeAdded"
                    >
                        <PlusIcon v-if="!added"/>
                        <CheckIcon v-else class="stroke-background"/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="top" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    {{ added ? 'Удалить из медиатеки' : 'Добавить в медиатеку' }}
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button variant="secondary" size="icon" class="rounded-full">
                        <ShareIcon/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="top" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    Поделиться
                </TooltipContent>
            </Tooltip>
        </div>
        <div class="flex gap-2 px-5" v-if="playlist && my">
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="secondary"
                        :class="cn(
                            'rounded-full',
                            (playlist.visibility === 'public' ? 'bg-blue-600 hover:bg-blue-700' : '')
                        )"
                        @click="onChangePrivacy"
                    >
                        <template v-if="playlist.visibility === 'public'">
                            <SparklesIcon/> Публичный
                        </template>
                        <template v-else>
                            <EyeOffIcon/> Скрытый
                        </template>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    {{ playlist.visibility === 'public' ? 'Сделать приватным' : 'Сделать публичным' }}
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button variant="secondary" class="rounded-full" @click="adding = true">
                        <PlusIcon/> Добавить
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    Добавить композиции в плейлист
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button variant="secondary" class="rounded-full" @click="editing = true">
                        <PenIcon/> Название и сведения
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    Изменить название, сведения и обложку
                </TooltipContent>
            </Tooltip>
            <Drawer v-model:open="adding" swipe-direction="right">
                <DrawerContent class="m-3 flex flex-col h-[calc(100dvh-1.5rem)] max-h-[calc(100dvh-1.5rem)] rounded-2xl">
                    <DrawerHeader>
                        <DrawerTitle class="text-lg">Добавление композиций</DrawerTitle>
                    </DrawerHeader>
                    <PlaylistAddTracks
                        v-model="playlist"
                        class="min-h-0 flex-1"
                    />
                    <DrawerFooter class="shrink-0">
                        <Button variant="secondary" class="bg-blue-600 hover:bg-blue-700" @click="adding = false">
                            Готово
                        </Button>
                    </DrawerFooter>
                </DrawerContent>
            </Drawer>
            <Dialog v-model:open="editing">
                <DialogContent class="rounded-3xl w-full max-w-xl sm:max-w-2xl" >
                    <DialogHeader>
                        <DialogTitle>Изменение сведений</DialogTitle>
                    </DialogHeader>
                    <PlaylistEdit
                        v-model:open="editing"
                        v-model:playlist="playlist"
                    />
                </DialogContent>
            </Dialog>
        </div>

        <div v-if="tracks.length" class="p-5">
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
                    <TableRow v-for="(track, index) in tracks" class="group border-0"
                              :class="cn( (!track.isPublic && !my) && 'blur-sm opacity-50 pointer-events-none' )">
                        <TableCell class="relative text-center first:rounded-l-xl" @click="onPlayTrack(track)">
                            <PlayingIndicator :playing="player.playing" :size="24" :class="cn(
                                'absolute left-[50%] top-[50%] translate-x-[-50%] translate-y-[-50%] ',
                                (current && player.playing && player.current?.id === track.id) ? '' : 'opacity-0',
                                'group-hover:opacity-0',
                            )"/>
                            <p :class="cn(
                                'font-medium text-muted-foreground group-hover:opacity-0',
                                (current && player.playing && player.current?.id === track.id) && 'opacity-0',
                                (current && player.current?.id === track.id) && 'text-primary',
                            )">{{ (index + 1) }}</p>
                            <PlayIcon :class="cn(
                                'absolute left-[50%] top-[50%] translate-x-[-50%] translate-y-[-50%] ',
                                'size-3 fill-white opacity-0',
                                (current && !player.playing || player.current?.id !== track.id) && 'group-hover:opacity-100',
                            )"/>
                            <PauseIcon :class="cn(
                                'absolute left-[50%] top-[50%] translate-x-[-50%] translate-y-[-50%]',
                                'size-3 fill-white opacity-0',
                                (current && player.playing && player.current?.id === track.id) && 'group-hover:opacity-100',
                            )"/>
                        </TableCell>
                        <TableCell class="flex gap-2">
                            <Cover :src="track.coverUrl" class="size-10 rounded-sm"/>
                            <div>
                                <p class="text-md font-medium"
                                   :class="{ 'text-primary': (current && player.current?.id === track.id) }">
                                    {{ track.title }}</p>
                                <RouterLink
                                    :to="{ name: 'Profile', params: { id: track.author.id } }"
                                    class="text-sm text-muted-foreground hover:underline"
                                >
                                    {{ track.author.displayName ?? track.author.username }}
                                </RouterLink>
                            </div>
                        </TableCell>
                        <TableCell class="font-medium text-muted-foreground select-none">
                            {{ onFormatDate(track.addedAt) }}
                        </TableCell>
                        <TableCell>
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
                        </TableCell>
                        <TableCell class="font-medium text-muted-foreground select-none">
                            {{ toFormatTime(track.durationMs / 1000) }}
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
                                    <DropdownMenuItem v-if="playlist && my" variant="destructive" @click="onDeleteFrom(track)">
                                        <TrashIcon/> Удалить из этого плейлиста
                                    </DropdownMenuItem>
                                </DropdownMenuContent>
                            </DropdownMenu>
                        </TableCell>
                    </TableRow>
                </TableBody>
            </Table>
        </div>
        <div v-else>
            <Empty>
                <EmptyHeader>
                    <EmptyMedia variant="icon">
                        <CircleDotIcon/>
                    </EmptyMedia>
                    <EmptyTitle>Плейлист пока что пуст</EmptyTitle>
                    <EmptyDescription v-if="!my">Дождитесь, пока автор добавит треки</EmptyDescription>
                </EmptyHeader>
                <EmptyContent v-if="my">
                    <Button variant="secondary" class="light rounded-full" @click="adding = true">
                        <PlusIcon/> Добавить
                    </Button>
                </EmptyContent>
            </Empty>
        </div>
    </PageView>
</template>
