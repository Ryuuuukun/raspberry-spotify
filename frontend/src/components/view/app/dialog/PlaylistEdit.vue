<script setup lang="ts">
import {PenIcon, XIcon} from "@lucide/vue";
import {Field, FieldGroup, FieldLabel} from "@/components/ui/field";
import {Textarea} from "@/components/ui/textarea";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";

import Cover from "@/components/view/app/Cover.vue";
import SelectMarker from "@/components/view/app/SelectMarker.vue";

import type {Tag} from "@/types/tag.ts";
import type {Genre} from "@/types/genre.ts";
import type {Playlist} from "@/types/playlist.ts";

import {client} from "@/api/axios.ts";
import {useTag} from "@/api/services/tag.ts";
import {useGenre} from "@/api/services/genre.ts";
import {usePlaylist} from "@/api/services/playlist.ts";

import {z} from "zod";
import {cn} from "cn";
import {useForm} from "vee-validate";
import {onMounted, ref, watch} from "vue";
import {toTypedSchema} from "@vee-validate/zod";

const open = defineModel<boolean>('open');
const playlist = defineModel<Playlist>('playlist', { required: true });

const tagService = useTag();
const genreService = useGenre();
const playlistService = usePlaylist();

const tags = ref<Tag[]>([]);
const genres = ref<Genre[]>([]);

const schema = z.object({
    title: z.string().trim()
        .min(2, 'Название должно содержать минимум 2 символа')
        .max(255, 'Название не может быть больше 255 символов'),
    description: z.string().trim()
        .max(255, 'Описание не может быть больше 255 символов')
        .optional()
});

const {
    defineField,
    handleSubmit
} = useForm({
    validationSchema: toTypedSchema(schema),
    initialValues: {
        title:       playlist.value.title,
        description: playlist.value.description ?? ''
    }
});

const [title, titleAttr] = defineField('title');
const [description, descriptionAttr] = defineField('description');

const selectedTags = ref<Tag[]>(playlist.value.tags);
const selectedGenres = ref<Genre[]>(playlist.value.genres);

const fileCoverInput = ref<HTMLInputElement | null>(null);
const cover = ref<File | null>(null);
const previewCover = ref<string | undefined>(undefined);
const deleteCover = ref<boolean>(false);

watch(() => open.value, value => {
    if (value) {
        onClearCover();
        title.value          = playlist.value.title;
        description.value    = playlist.value.description ?? '';
        selectedTags.value   = playlist.value.tags;
        selectedGenres.value = playlist.value.genres;
    }
});

onMounted(async () => {
    tags.value = await tagService.all();
    genres.value = await genreService.all();
});

const onSubmit = handleSubmit(async values => {
    try {
        const coverKey = cover.value ? await onUploadCover() : null;

        playlist.value = await playlistService.update(playlist.value.id, {
            title: values.title,
            description: values.description ?? '',

            coverKey: coverKey,

            deleteCover: deleteCover.value,

            tagIds: selectedTags.value.map(e => e.id),
            genreIds: selectedGenres.value.map(e => e.id)
        });

        open.value = false;
    } catch (e) {
        console.error(e);
    }
});

async function onUploadCover() {
    try {
        const { url, key } = (await client.get(`/api/stream/covers/upload-link`, {
            params: {
                filename: crypto.randomUUID()
            }
        })).data;

        const response = await fetch(url, {
            method: 'PUT',
            body: cover.value
        });

        if (!response.ok) {
            throw new Error('Не удалось загрузить файл в хранилище');
        }

        return key;
    } finally {

    }
}

function onCoverPicker() {
    fileCoverInput.value?.click();
}

function onHandleCover(event: Event) {
    const select = (event.target as HTMLInputElement).files?.[0];

    if (previewCover.value) {
        URL.revokeObjectURL(previewCover.value);
    }
    if (select) {
        deleteCover.value = false;

        cover.value = select;
        previewCover.value = URL.createObjectURL(select);
    } else {
        cover.value = null;
    }
}

function onClearCover() {
    if (previewCover.value) {
        URL.revokeObjectURL(previewCover.value);
        cover.value = null;
        previewCover.value = undefined;
    } else {
        deleteCover.value = true;
    }
}
</script>

<template>
    <form @submit.prevent="onSubmit">
        <div class="grid grid-cols-2 items-center gap-5">
            <div class="group relative h-fit flex items-center justify-center p-5 border border-dashed rounded-2xl">
                <Cover
                    class="w-full rounded-sm transition-filter duration-200 group-hover:brightness-40"
                    :src="previewCover ?? (deleteCover ? '' : playlist.coverUrl)"
                    @click="onCoverPicker"
                />
                <PenIcon
                    :class="cn(
                        'transition-opacity duration-150 opacity-0 group-hover:opacity-100 pointer-events-none',
                        'size-[20%] absolute top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]'
                    )"
                />
                <Button variant="ghost" size="icon" @click="onClearCover"
                    :class="cn(
                        'absolute right-7 top-7 rounded-full hover:bg-foreground/25',
                        'transition-opacity duration-150 opacity-0 group-hover:opacity-100'
                    )"
                >
                    <XIcon/>
                </Button>
                <input
                    ref="fileCoverInput"
                    type="file"
                    accept=".png,.jpg"
                    class="hidden"
                    @change="onHandleCover"
                />
            </div>
            <FieldGroup class="gap-4">
                <Field>
                    <FieldLabel for="playlist-title">Название</FieldLabel>
                    <Input
                        id="playlist-title"
                        v-bind="titleAttr"
                        v-model="title"
                    />
                </Field>
                <Field>
                    <FieldLabel for="playlist-desc">Описание</FieldLabel>
                    <Textarea
                        id="playlist-desc"
                        v-bind="descriptionAttr"
                        v-model="description"
                        class="resize-none"
                    />
                </Field>
                <div class="grid grid-cols-2 gap-3">
                    <Field>
                        <FieldLabel>Теги</FieldLabel>
                        <SelectMarker
                            v-model="selectedTags"
                            :data="tags"
                        />
                    </Field>
                    <Field>
                        <FieldLabel>Жанры</FieldLabel>
                        <SelectMarker
                            v-model="selectedGenres"
                            :data="genres"
                        />
                    </Field>
                </div>
                <Field>
                    <Button type="submit" variant="secondary" class="bg-blue-600 hover:bg-blue-700">
                        Сохранить
                    </Button>
                </Field>
            </FieldGroup>
        </div>
    </form>
</template>
