<script setup lang="ts">
import {
    Empty,
    EmptyContent,
    EmptyDescription,
    EmptyHeader,
    EmptyMedia,
    EmptyTitle
} from "@/components/ui/empty/index.ts";
import {EighthNote, CircleDotIcon, XIcon} from '@lucide/vue';
import {Field, FieldLabel, FieldLegend} from "@/components/ui/field/index.ts";
import {Separator} from "@/components/ui/separator/index.ts";
import {PageView} from "@/components/ui/page-view/index.js";
import {Button} from "@/components/ui/button/index.ts";
import {Input} from "@/components/ui/input/index.ts";

import UploadTracksTable from "@/components/view/app/upload/UploadTracksTable.vue";
import UploadMarkSelect from "@/components/view/app/upload/UploadMarkSelect.vue";

import type {Tag} from "@/types/tag.ts";
import type {Genre} from "@/types/genre.ts";

import {useTag} from "@/api/services/tag.ts";
import {useGenre} from "@/api/services/genre.ts";
import {useTrack} from "@/api/services/track.ts";
import client from "@/api/axios.ts";

import {toTypedSchema} from "@vee-validate/zod";
import {onMounted, ref} from "vue";
import {useForm} from "vee-validate";
import {z} from 'zod';
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle
} from "@/components/ui/dialog";
import {getColorSync} from "colorthief";


const schema = z.object({
    title: z.string()
        .trim()
        .min(2, 'Название должно содержать минимум 2 символа')
        .max(255, 'Максимум 100 символов'),
    audio: z.custom(file => file instanceof File, 'Выберите аудиофайл'),
    cover: z.custom(file => file instanceof File, 'Выберите обложку')
});

const {
    defineField,
    handleSubmit
} = useForm({
    validationSchema: toTypedSchema(schema),
    initialValues: {
        title: '',
        audio: undefined,
        cover: undefined,
    }
});

const tagService = useTag();
const genreService = useGenre();
const trackService = useTrack();

const tags = ref<Tag[]>([]);
const genres = ref<Genre[]>([]);

const selectedTags = ref<Tag[]>([]);
const selectedGenres = ref<Genre[]>([]);

const [title, titleAttrs] = defineField('title');
const [audio] = defineField('audio');
const [cover] = defineField('cover');

const fileCoverInput = ref<HTMLInputElement | null>(null);
const fileAudioInput = ref<HTMLInputElement | null>(null);

const fileCoverUrl = ref<string | null>(null);
const fileAudioUrl = ref<string | null>(null);

const previewCover = ref<string | undefined>(undefined);
const previewColor = ref<string | undefined>(undefined);


onMounted(() => {
    onLoadMarks();
});

async function onLoadMarks() {
    tags.value = await tagService.all();
    genres.value = await genreService.all();
}

function onAudioPicker() { fileAudioInput.value?.click(); }
function onCoverPicker() { fileCoverInput.value?.click(); }

function onHandleAudio(event: Event) {
    const select = (event.target as HTMLInputElement).files?.[0];

    fileAudioUrl.value = null;
    if (select) {
        audio.value = select;
    } else {
        audio.value = null;
    }
}

function onHandleCover(event: Event) {
    const select = (event.target as HTMLInputElement).files?.[0];

    fileCoverUrl.value = null;
    if (previewCover.value) {
        URL.revokeObjectURL(previewCover.value);
    }
    if (select) {
        cover.value = select;
        previewCover.value = URL.createObjectURL(select);
        onExtractColors(previewCover.value);
    } else {
        cover.value = null;
    }
}

async function onExtractColors(url: string) {
    try {
        const img = new Image();
        img.src = url;
        await img.decode();

        const dominant = getColorSync(img);
        if (dominant) {
            previewColor.value = dominant.css('rgb');
        }
    } catch (e) {
        console.error(e);
    }
}

function onClearCover() {
    cover.value = null;
    fileCoverUrl.value = null;

    previewColor.value = undefined;
    if (previewCover.value) {
        URL.revokeObjectURL(previewCover.value);
    }
}

function onClearAudio() {
    audio.value = null;
    fileAudioUrl.value = null;
}

async function onUploadFile(file: File, type: 'covers' | 'tracks') {
    try {
        const { url, key } = (await client.get(`/api/stream/${type}/upload-link`, {
            params: {
                filename: file.name
            }
        })).data;

        const response = await fetch(url, {
            method: 'PUT',
            body: file
        });

        if (!response.ok) {
            throw new Error('Не удалось загрузить файл в хранилище');
        }

        return key;
    } finally {

    }
}

function getAudioDuration(file: File): Promise<number> {
    return new Promise((resolve, reject) => {
        const audio = new Audio();
        const objectUrl = URL.createObjectURL(file);

        audio.preload = "metadata";

        audio.onloadedmetadata = () => {
            const duration = Math.round(audio.duration * 1000);

            URL.revokeObjectURL(objectUrl);
            resolve(duration);
        };

        audio.onerror = () => {
            URL.revokeObjectURL(objectUrl);
            reject(new Error('Не удалось определить длительность аудио'));
        };

        audio.src = objectUrl;
    });
}

function onClearSubmit() {
    onClearCover();
    onClearAudio();
    title.value = '';
    selectedTags.value = [];
    selectedGenres.value = [];
}

const onSubmit = handleSubmit(async (values) => {
    try {
        const audioKey = await onUploadFile(values.audio, 'tracks');
        const coverKey = await onUploadFile(values.cover, 'covers');

        const audioDuration = await getAudioDuration(values.audio);

        await trackService.create({
            title:      values.title,

            fileKey:    audioKey,
            coverArt:   coverKey,

            durationMs: audioDuration,

            genreIds:   selectedGenres.value.map(e => e.id),
            tagIds:     selectedTags.value.map(e => e.id)
        });
    } catch (error) {
        console.error(error);
    }
});

const createDialogOpen = ref(false);
const createType = ref<'tag' | 'genre'>('tag');
const createName = ref('');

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
    <PageView
        :show-arrows="false"
        content-class="p-5 space-y-5"
        title="Загрузить композицию"
    >
        <div class="space-y-10">
            <p class="text-2xl font-bold">Загрузить композицию</p>
            <form class="grid grid-cols-3 gap-5" @submit.prevent="onSubmit">
                <input
                    ref="fileAudioInput"
                    type="file"
                    accept=".mp3,audio/mpeg"
                    class="hidden"
                    @change="onHandleAudio"
                />
                <Empty class="relative border border-dashed gap-2">
                    <EmptyHeader v-if="!audio">
                        <EmptyMedia variant="icon"><EighthNote/></EmptyMedia>
                        <EmptyTitle>Аудиофайл</EmptyTitle>
                        <EmptyDescription>Выберите аудиофайл композиции</EmptyDescription>
                    </EmptyHeader>
                    <EmptyContent v-if="!audio" class="p-5">
                        <Button variant="secondary" @click="onAudioPicker">
                            Выбрать
                        </Button>
                    </EmptyContent>
                    <div v-if="audio" class="space-y-2">
                        <p class="font-medium">{{ audio.name }}</p>
                        <p class="text-sm text-muted-foreground">{{ audio.type }}</p>
                    </div>
                    <Button v-if="audio" variant="ghost" size="icon" class="absolute right-4 top-4" @click="onClearAudio">
                        <XIcon/>
                    </Button>
                </Empty>
                <Empty class="relative border border-dashed gap-2" :style="{
                    ...{ 'background-color': previewColor ? `color-mix(in srgb, ${previewColor} 25%, transparent)` : undefined }
                }">
                    <input
                        ref="fileCoverInput"
                        type="file"
                        accept=".png,.jpg"
                        class="hidden"
                        @change="onHandleCover"
                    />
                    <EmptyHeader v-if="!cover">
                        <EmptyMedia variant="icon"><CircleDotIcon/></EmptyMedia>
                        <EmptyTitle>Обложка</EmptyTitle>
                        <EmptyDescription>Выберите обложку для своей композиции</EmptyDescription>
                    </EmptyHeader>
                    <EmptyContent v-if="!cover" class="p-5">
                        <Button variant="secondary" @click="onCoverPicker">
                            Выбрать
                        </Button>
                    </EmptyContent>
                    <img v-if="cover" :src="previewCover" alt="" class="w-70 rounded-lg aspect-square"/>
                    <Button v-if="cover" variant="link" size="icon" class="absolute right-4 top-4" @click="onClearCover">
                        <XIcon/>
                    </Button>
                </Empty>
                <Field>
                    <FieldLegend>Информация о композиции</FieldLegend>
                    <FieldLabel>Название</FieldLabel>
                    <Input
                        v-model="title"
                        v-bind="titleAttrs"
                        placeholder="Название"
                    />
                    <FieldLabel>Теги</FieldLabel>
                    <UploadMarkSelect
                        v-model="selectedTags"
                        :data="tags"
                        placeholder="Выберите теги..."
                        @create="onOpenCreate('tag')"
                    />
                    <FieldLabel>Жанры</FieldLabel>
                    <UploadMarkSelect
                        v-model="selectedGenres"
                        :data="genres"
                        placeholder="Выберите жанры..."
                        @create="onOpenCreate('genre')"
                    />
                    <Button variant="secondary" class="w-full" @click="onClearSubmit">
                        Сбросить
                    </Button>
                    <Button class="bg-blue-600 hover:bg-blue-700 text-accent-foreground">
                        Загрузить
                    </Button>
                </Field>
            </form>
        </div>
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
        <Separator/>
        <div class="space-y-10">
            <p class="text-2xl font-bold">Загруженные композиции</p>
            <UploadTracksTable/>
        </div>
    </PageView>
</template>
