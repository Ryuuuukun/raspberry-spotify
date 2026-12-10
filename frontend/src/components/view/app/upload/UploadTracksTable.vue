<script setup lang="ts">
import {EllipsisIcon, EyeOffIcon, FileInputIcon, LinkIcon, PenIcon, CircleDotIcon, SparklesIcon, TrashIcon, AudioWaveformIcon, ChevronLeftIcon, ChevronRightIcon, ChevronsLeftIcon, ChevronsRightIcon} from "@lucide/vue";
import {Table, TableBody, TableRow, TableCell, TableHead, TableHeader} from "@/components/ui/table";
import {Skeleton} from "@/components/ui/skeleton";
import {Button} from "@/components/ui/button";
import {Badge} from "@/components/ui/badge";
import {
    DropdownMenu,
    DropdownMenuContent, DropdownMenuGroup, DropdownMenuItem,
    DropdownMenuSeparator,
    DropdownMenuTrigger
} from "@/components/ui/dropdown-menu";

import type {Track, TrackUpdate} from "@/types/track.ts";
import type {Pageable} from "@/types/page.ts";

import {useTrack} from "@/api/services/track.ts";
import {onMounted, ref, watch} from "vue";
import {Empty, EmptyDescription, EmptyMedia, EmptyTitle} from "@/components/ui/empty";

const service = useTrack();

const tracks = ref<Track[] | null>(null);
const pageable = ref<Pageable & { total: number }>({
    page:  0,
    size:  10,
    total: 0,
    sort:  ''
});

watch(() => pageable.value.page, async value => {
    if (value != null) {
        await onLoad();
    }
});

const loading = ref(false);
const error = ref<string | null>(null);

onMounted(() => {
    onLoad();
});

async function onLoad() {
    if (pageable.value.page >= 0 && pageable.value.page < pageable.value.total || !pageable.value.total) {
        loading.value = true;
        error.value = null;
        try {
            const page = await service.my(pageable.value);

            tracks.value = page.content;
            pageable.value.total = page.page.totalPages;
        } catch (e) {

        } finally {
            loading.value = false;
        }
    }
}

function onFormatDate(date: string) {
    return new Date(date).toLocaleDateString("ru-RU", {
        day: "numeric",
        month: "long",
        year: "numeric",
        timeZone: "Europe/Moscow"
    });
}

async function onUpdatePublic(track: Track) {
    const request: TrackUpdate = {
        ...track,
        isPublic: !track.isPublic,
        tagIds:   track.tags?.map(e => e.id),
        genreIds: track.genres?.map(e => e.id)
    };

    try {
        await service.update(track.id, request);
        await onLoad();
    } catch (e) {

    }
}

async function onDelete(track: Track) {
    try {
        await service.remove(track.id);
    } catch (e) {

    }
}
</script>

<template>
    <div class="space-y-2">
        <div class="rounded-md overflow-hidden border">
            <Table>
                <TableHeader class="bg-muted/50">
                    <TableRow class="h-12">
                        <TableHead>

                        </TableHead>
                        <TableHead>
                            <Button variant="ghost">
                                Название
                            </Button>
                        </TableHead>
                        <TableHead>
                            <Button variant="ghost">
                                Статус
                            </Button>
                        </TableHead>
                        <TableHead>
                            <Button variant="ghost">
                                Дата загрузки
                            </Button>
                        </TableHead>
                        <TableHead>
                            <Button variant="ghost">
                                Дата обновления
                            </Button>
                        </TableHead>
                        <TableHead>

                        </TableHead>
                    </TableRow>
                </TableHeader>
                <TableBody>
                    <TableRow v-for="track in tracks">
                        <TableCell class="w-px text-center">
                            <Skeleton class="size-10 rounded-md mx-auto"/>
                        </TableCell>
                        <TableCell>
                            <p>{{ track.title }}</p>
                        </TableCell>
                        <TableCell>
                            <Badge :variant="track.isPublic ? 'default' : 'secondary'" :class="{ 'bg-blue-600 text-white': track.isPublic }">
                                <SparklesIcon v-if="track.isPublic"/>
                                <EyeOffIcon v-else/>
                                {{ track.isPublic ? 'Публичный' : 'Не публичный' }}
                            </Badge>
                        </TableCell>
                        <TableCell>
                            <p>{{ onFormatDate(track.createdAt) }}</p>
                        </TableCell>
                        <TableCell>
                            <p>{{ onFormatDate(track.updatedAt) }}</p>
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
                                    <DropdownMenuItem>
                                        <PenIcon/>
                                        <p>Изменить</p>
                                    </DropdownMenuItem>
                                    <DropdownMenuItem>
                                        <FileInputIcon/>
                                        <p>Заменить файл</p>
                                    </DropdownMenuItem>
                                    <DropdownMenuItem>
                                        <CircleDotIcon/>
                                        <p>Изменить обложку</p>
                                    </DropdownMenuItem>
                                    <DropdownMenuItem>
                                        <LinkIcon/>
                                        <p>Поделиться</p>
                                    </DropdownMenuItem>
                                    <DropdownMenuSeparator/>
                                    <DropdownMenuGroup>
                                        <DropdownMenuItem variant="destructive" @click="onDelete(track)">
                                            <TrashIcon/>
                                            <p>Удалить</p>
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
        <div v-if="pageable.total" class="flex items-center justify-end gap-10">
            <p class="text-md text-muted-foreground">
                Страница {{ (pageable.page + 1) }} из {{ pageable.total }}
            </p>
            <div class="flex gap-2">
                <Button variant="secondary" size="icon"
                        :disabled="pageable.page === 0"
                        @click="pageable.page = 0"
                >
                    <ChevronsLeftIcon/>
                </Button>
                <Button variant="secondary" size="icon"
                        :disabled="pageable.page <= 0"
                        @click="pageable.page -= 1"
                >
                    <ChevronLeftIcon/>
                </Button>
                <Button variant="secondary" size="icon"
                        :disabled="!(pageable.page < pageable.total - 1)"
                        @click="pageable.page += 1"
                >
                    <ChevronRightIcon/>
                </Button>
                <Button variant="secondary" size="icon"
                        :disabled="!(pageable.page < pageable.total - 1)"
                        @click="pageable.page = pageable.total - 1"
                >
                    <ChevronsRightIcon/>
                </Button>
            </div>
        </div>
    </div>
</template>