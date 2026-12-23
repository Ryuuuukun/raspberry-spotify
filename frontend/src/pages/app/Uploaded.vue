<script setup lang="ts">
import {
    XIcon,
    SearchIcon,
    EllipsisIcon,
    EyeOffIcon,
    LinkIcon,
    PenIcon,
    CircleDotIcon,
    SparklesIcon,
    TrashIcon,
    AudioWaveformIcon,
    ChevronLeftIcon,
    ChevronRightIcon,
    ChevronsLeftIcon,
    ChevronsRightIcon,
    CircleStarIcon,
    CalendarPlusIcon,
    CalendarSyncIcon,
    TagIcon,
    ChevronUpIcon,
    ChevronDownIcon,
} from "@lucide/vue";
import {
    DropdownMenu,
    DropdownMenuContent, DropdownMenuGroup, DropdownMenuItem,
    DropdownMenuSeparator,
    DropdownMenuTrigger
} from "@/components/ui/dropdown-menu";
import {Empty, EmptyDescription, EmptyMedia, EmptyTitle} from "@/components/ui/empty";
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle
} from "@/components/ui/dialog";
import {Table, TableBody, TableRow, TableCell, TableHead, TableHeader} from "@/components/ui/table";
import {PageView} from "@/components/ui/page-view";
import {Input} from "@/components/ui/input";
import {Button} from "@/components/ui/button";
import {Badge} from "@/components/ui/badge";

import SelectMarker from "@/components/view/app/SelectMarker.vue";
import UploadIcon from "@/components/icon/UploadIcon.vue";
import TrackEdit from "@/components/view/app/dialog/TrackEdit.vue";
import Rotate from "@/components/view/app/effect/Rotate.vue";
import Cover from "@/components/view/app/Cover.vue";

import type {Track, TrackUpdate} from "@/types/track.ts";
import type {Pageable} from "@/types/page.ts";
import type {Genre} from "@/types/genre.ts";
import type {Tag} from "@/types/tag.ts";

import {useTrack} from "@/api/services/track.ts";
import {useGenre} from "@/api/services/genre.ts";
import {useTag} from "@/api/services/tag.ts";
import {search} from "@/api/axios.ts";

import {onMounted, ref, watch} from "vue";
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {cn} from "cn";

const trackService = useTrack();
const genreService = useGenre();
const tagService = useTag();

const tracks = ref<Track[]>([]);
const genres = ref<Genre[]>([]);
const tags = ref<Tag[]>([]);

const query = ref('');

const pageable = ref<Pageable & { total: number }>({
    page:  0,
    size:  10,
    total: 0,
    sort:  ''
});

const sortField = ref<'title' | 'isPublic' | 'createdAt' | 'updatedAt'>('title');
const sortOrder = ref<'asc' | 'desc'>('asc');

watch(() => pageable.value.page, async value => {
    if (value != null) await onLoad();
});

watch(() => query.value, async _ => await onLoad());

const loading = ref(false);
const error = ref<string | null>(null);

onMounted(() => {
    onChangeSort('title');
});

async function onLoad() {
    if (pageable.value.page >= 0 && pageable.value.page < pageable.value.total || !pageable.value.total) {
        loading.value = true;
        error.value = null;
        try {
            tags.value = await tagService.all();
            genres.value = await genreService.all();

            const page = (await search.get('/api/search', {
                params: {
                    q: query.value,
                    type: 'TRACKS',
                    scope: 'OWN',

                    page: pageable.value.page,
                    size: pageable.value.size,
                    sort: pageable.value.sort
                }
            })).data.tracks;

            tracks.value = page.content;
            pageable.value.total = page.page.totalPages;
        } catch (e) {
            console.error(e);
        } finally {
            loading.value = false;
        }
    }
}

async function onChangeSort(field: 'title' | 'isPublic' | 'createdAt' | 'updatedAt') {
    if (sortField.value !== field) {
        sortField.value = field;
        sortOrder.value = 'asc';
    } else {
        sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc';
    }

    pageable.value.sort = `${sortField.value},${sortOrder.value}`;
    await onLoad();
}

function onFormatDate(date: string) {
    return new Date(date).toLocaleDateString("ru-RU", {
        day: "numeric",
        month: "long",
        year: "numeric",
        timeZone: "Europe/Moscow"
    });
}

async function onUpdate(track: Track) {
    const request: TrackUpdate = {
        ...track,
        tagIds:   track.tags?.map(e => e.id),
        genreIds: track.genres?.map(e => e.id)
    };

    try {
        await trackService.update(track.id, request);
        await onLoad();
    } catch (e) {
        console.error(e);
    }
}

async function onUpdatePublic(track: Track) {
    try {
        await trackService.update(track.id, {
            isPublic: !track.isPublic
        });
        await onLoad();
    } catch (e) {
        console.error(e);
    }
}

async function onDelete(track: Track) {
    try {
        await trackService.remove(track.id);
        await onLoad();
    } catch (e) {
        console.error(e);
    }
}

const createDialogOpen = ref(false);
const createType = ref<'tag' | 'genre'>('tag');
const createName = ref('');

const editingTrackOpen = ref(false);
const editingTrack = ref<Track | null>(null);

watch(() => editingTrackOpen.value, async () => await onLoad());

function onOpenCreate(type: 'tag' | 'genre') {
    createType.value = type;
    createName.value = '';
    createDialogOpen.value = true;
}

async function onCreateMark() {
    const name = createName.value.trim();
    if (!name) return;

    try {
        if (createType.value === 'tag') {
            await tagService.create({ name });
            tags.value = await tagService.all();
        } else {
            await genreService.create({ name });
            genres.value = await genreService.all();
        }

        createDialogOpen.value = false;
    } catch (e) {
        console.error(e);
    }
}
</script>

<template>
    <PageView>
        <template #header>
            <p class="text-xl font-bold">Добавленные файлы</p>
        </template>
        <div
            class="@container relative flex items-end p-5 gap-5 w-full bg-[#1E1E54]/45 transition-colors"
        >
            <Rotate>
                <UploadIcon class="size-[20cqw] min-w-30 min-h-30 max-w-60 max-h-60 rounded-lg z-1"/>
            </Rotate>
            <div class="space-y-5 z-1">
                <div class="space-y-2 pb-10">
                    <p class="lg:text-8xl md:text-6xl text-4xl font-black">Добавленные файлы</p>
                </div>
            </div>
            <div
                :class="cn(
                    'absolute w-full h-80 left-0 top-full pointer-events-none transition-[--bg-color]',
                    'bg-linear-to-b from-[#1E1E54]/15 to-[#1E1E54]/0'
                )"
            />
        </div>
        <div class="space-y-5 p-5">
            <div class="flex gap-2">
                <InputGroup class="max-w-100 rounded-full">
                    <InputGroupAddon>
                        <SearchIcon/>
                    </InputGroupAddon>
                    <InputGroupInput placeholder="Поиск..." v-model="query"/>
                </InputGroup>
                <Button variant="secondary" size="icon" class="rounded-full" @click="query = ''">
                    <XIcon/>
                </Button>
                <div class="flex-1"/>
                <div v-if="pageable.total" class="flex items-center justify-end gap-10">
                    <p class="text-md text-muted-foreground">
                        Страница {{ (pageable.page + 1) }} из {{ pageable.total }}
                    </p>
                    <div class="flex gap-2">
                        <Button variant="secondary" size="icon" class="rounded-full"
                            :disabled="pageable.page === 0"
                            @click="pageable.page = 0"
                        >
                            <ChevronsLeftIcon/>
                        </Button>
                        <Button variant="secondary" size="icon" class="rounded-full"
                            :disabled="pageable.page <= 0"
                            @click="pageable.page -= 1"
                        >
                            <ChevronLeftIcon/>
                        </Button>
                        <Button variant="secondary" size="icon" class="rounded-full"
                            :disabled="!(pageable.page < pageable.total - 1)"
                            @click="pageable.page += 1"
                        >
                            <ChevronRightIcon/>
                        </Button>
                        <Button variant="secondary" size="icon" class="rounded-full"
                            :disabled="!(pageable.page < pageable.total - 1)"
                            @click="pageable.page = pageable.total - 1"
                        >
                            <ChevronsRightIcon/>
                        </Button>
                    </div>
                </div>
            </div>
            <div class="rounded-md overflow-hidden border" :class="{ 'border-dashed': !pageable.total }">
                <Table v-if="pageable.total">
                    <TableHeader class="bg-muted/50">
                        <TableRow class="h-12">
                            <TableHead>

                            </TableHead>
                            <TableHead>
                                <Button variant="ghost" @click="onChangeSort('title')">
                                    <CircleDotIcon/> Название
                                    <ChevronUpIcon v-if="sortOrder === 'asc' && sortField === 'title'"/>
                                    <ChevronDownIcon v-if="sortOrder === 'desc' && sortField === 'title'"/>
                                </Button>
                            </TableHead>
                            <TableHead>
                                <Button variant="ghost" @click="onChangeSort('isPublic')">
                                    <CircleStarIcon/> Статус
                                    <ChevronUpIcon v-if="sortOrder === 'asc' && sortField === 'isPublic'"/>
                                    <ChevronDownIcon v-if="sortOrder === 'desc' && sortField === 'isPublic'"/>
                                </Button>
                            </TableHead>
                            <TableHead class="text-center" @click="onChangeSort('createdAt')">
                                <Button variant="ghost">
                                    <CalendarPlusIcon/> Дата загрузки
                                    <ChevronUpIcon v-if="sortOrder === 'asc' && sortField === 'createdAt'"/>
                                    <ChevronDownIcon v-if="sortOrder === 'desc' && sortField === 'createdAt'"/>
                                </Button>
                            </TableHead>
                            <TableHead class="text-center">
                                <Button variant="ghost" @click="onChangeSort('updatedAt')">
                                    <CalendarSyncIcon/> Дата обновления
                                    <ChevronUpIcon v-if="sortOrder === 'asc' && sortField === 'updatedAt'"/>
                                    <ChevronDownIcon v-if="sortOrder === 'desc' && sortField === 'updatedAt'"/>
                                </Button>
                            </TableHead>
                            <TableHead>
                                <Button variant="ghost">
                                    <TagIcon/> Теги
                                </Button>
                            </TableHead>
                            <TableCell>
                                <Button variant="ghost">
                                    <TagIcon/> Жанры
                                </Button>
                            </TableCell>
                            <TableHead>

                            </TableHead>
                        </TableRow>
                    </TableHeader>
                    <TableBody>
                        <TableRow v-for="track in tracks">
                            <TableCell class="w-px text-center">
                                <Cover class="min-w-10" :src="track.coverUrl"/>
                            </TableCell>
                            <TableCell>
                                <p>{{ track.title }}</p>
                            </TableCell>
                            <TableCell class="w-40">
                                <Badge :variant="track.isPublic ? 'default' : 'secondary'" :class="{ 'bg-blue-600 text-white': track.isPublic }">
                                    <SparklesIcon v-if="track.isPublic"/>
                                    <EyeOffIcon v-else/>
                                    {{ track.isPublic ? 'Публичный' : 'Не публичный' }}
                                </Badge>
                            </TableCell>
                            <TableCell class="text-center">
                                <p>{{ onFormatDate(track.createdAt) }}</p>
                            </TableCell>
                            <TableCell class="text-center">
                                <p>{{ onFormatDate(track.updatedAt) }}</p>
                            </TableCell>
                            <TableCell class="max-w-40">
                                <SelectMarker
                                    v-model="track.tags"
                                    :data="tags"
                                    placeholder="Выберите теги..."
                                    @update="onUpdate(track)"
                                    @create="onOpenCreate('tag')"
                                />
                            </TableCell>
                            <TableCell class="max-w-40">
                                <SelectMarker
                                    v-model="track.genres"
                                    :data="genres"
                                    placeholder="Выберите жанры..."
                                    @update="onUpdate(track)"
                                    @create="onOpenCreate('genre')"
                                />
                            </TableCell>
                            <TableCell class="w-px text-center">
                                <DropdownMenu>
                                    <DropdownMenuTrigger>
                                        <Button variant="ghost" size="icon">
                                            <EllipsisIcon/>
                                        </Button>
                                    </DropdownMenuTrigger>
                                    <DropdownMenuContent side="left" class="w-50 shadow-2xl">
                                        <DropdownMenuItem @click="onUpdatePublic(track)">
                                            <SparklesIcon v-if="!track.isPublic"/>
                                            <EyeOffIcon v-else/>
                                            <p>{{ track.isPublic ? 'Скрыть' : 'Опубликовать' }}</p>
                                        </DropdownMenuItem>
                                        <DropdownMenuItem @click="editingTrack = track; editingTrackOpen = true;">
                                            <PenIcon/> Изменить
                                        </DropdownMenuItem>
                                        <DropdownMenuItem>
                                            <LinkIcon/> Поделиться
                                        </DropdownMenuItem>
                                        <DropdownMenuSeparator/>
                                        <DropdownMenuGroup>
                                            <DropdownMenuItem variant="destructive" @click="onDelete(track)">
                                                <TrashIcon/> Удалить
                                            </DropdownMenuItem>
                                        </DropdownMenuGroup>
                                    </DropdownMenuContent>
                                </DropdownMenu>
                            </TableCell>
                        </TableRow>
                    </TableBody>
                </Table>
                <div v-if="!pageable.total" class="w-full text-center">
                    <Empty class="gap-2">
                        <EmptyMedia variant="icon">
                            <AudioWaveformIcon/>
                        </EmptyMedia>
                        <EmptyTitle>Загруженных композиций пока что нет</EmptyTitle>
                        <EmptyDescription>Загруженных композиций пока что нет - загрузите аудиофайлы, чтобы они появились в этом списке.</EmptyDescription>
                    </Empty>
                </div>
            </div>
            <Dialog v-model:open="editingTrackOpen">
                <DialogContent class="rounded-3xl w-full max-w-xl sm:max-w-2xl">
                    <DialogHeader>
                        <DialogTitle>Изменение сведений</DialogTitle>
                    </DialogHeader>
                    <TrackEdit v-if="editingTrack" v-model:open="editingTrackOpen" v-model:track="editingTrack"/>
                </DialogContent>
            </Dialog>
            <Dialog v-model:open="createDialogOpen">
                <DialogContent>
                    <form @submit.prevent="onCreateMark">
                        <DialogHeader>
                            <DialogTitle>
                                Новый {{ createType === 'tag' ? 'тег' : 'жанр' }}
                            </DialogTitle>
                            <DialogDescription>
                                Укажите название {{ createType === 'tag' ? 'тега' : 'жанра' }}
                            </DialogDescription>
                        </DialogHeader>
                        <div class="py-5">
                            <Input v-model="createName"/>
                        </div>
                        <DialogFooter>
                            <Button variant="ghost" @click="createDialogOpen = false">
                                Отмена
                            </Button>
                            <Button type="submit" :disabled="!createName.trim()">
                                Создать
                            </Button>
                        </DialogFooter>
                    </form>
                </DialogContent>
            </Dialog>
        </div>
    </PageView>
</template>