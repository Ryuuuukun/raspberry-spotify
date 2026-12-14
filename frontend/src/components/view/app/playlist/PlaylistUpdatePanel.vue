<script setup lang="ts">
import {Dialog, DialogContent, DialogHeader, DialogTitle} from "@/components/ui/dialog";
import {Field, FieldGroup, FieldLabel} from "@/components/ui/field";
import {Textarea} from "@/components/ui/textarea";
import {EyeOffIcon, PenIcon, PlusIcon, SparklesIcon} from "@lucide/vue";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";

import Cover from "@/components/view/app/Cover.vue";
import SelectMarker from "@/components/view/app/SelectMarker.vue";

import type {Tag} from "@/types/tag.ts";
import type {Genre} from "@/types/genre.ts";
import type {Playlist} from "@/types/playlists.ts";

import {useTag} from "@/api/services/tag.ts";
import {useGenre} from "@/api/services/genre.ts";
import {usePlaylist} from "@/api/services/playlist.ts";

import {z} from "zod";
import {cn} from "cn";
import {useForm} from "vee-validate";
import {onMounted, ref, watch} from "vue";
import {toTypedSchema} from "@vee-validate/zod";

const tagService = useTag();
const genreService = useGenre();
const playlistService = usePlaylist();

const tags = ref<Tag[]>([]);
const genres = ref<Genre[]>([]);
const model = defineModel<Playlist>({
    required: true
});

const schema = z.object({
    title:       z.string().trim()
                    .min(2, 'Название должно содержать минимум 2 символа')
                    .max(255, 'Название не может быть больше 255 символов'),
    description: z.string().trim()
                    .max(255, 'Описание не может быть больше 255 символов')
                    .nullish()
});

const {
    defineField,
    handleSubmit
} = useForm({
    validationSchema: toTypedSchema(schema),
    initialValues: {
        title:       model.value.title,
        description: model.value.description
    }
});

const [title, titleAttr] = defineField('title');
const [description, descriptionAttr] = defineField('description');

const selectedTags = ref<Tag[]>(model.value.tags);
const selectedGenres = ref<Genre[]>(model.value.genres);

const updating = ref(false);
watch(updating, value => {
    if (value) {
        title.value = model.value.title;
        description.value = model.value.description;
        selectedTags.value = model.value.tags;
        selectedGenres.value = model.value.genres;
    }
});

onMounted(async () => {
    tags.value = await tagService.all();
    genres.value = await genreService.all();
});

const onSubmit = handleSubmit(async values => {
    try {
        model.value = await playlistService.update(model.value.id, {
            title: values.title,
            description: values.description ?? '',

            tagIds: selectedTags.value.map(e => e.id),
            genreIds: selectedGenres.value.map(e => e.id)
        });
    } catch (e) {
        console.error(e);
    }
});

async function onUpdateVisibility() {
    try {
        model.value = await playlistService.update(model.value.id, {
            visibility: model.value.visibility === 'public' ? 'private' : 'public'
        });
    } catch (e) {
        console.error(e);
    }
}
</script>

<template>
    <div class="flex gap-2">
        <Button
            variant="secondary"
            :class="cn(
                        'rounded-full',
                        (model.visibility === 'public' ? 'bg-blue-600 hover:bg-blue-700' : '')
                    )"
            @click="onUpdateVisibility"
        >
            <template v-if="model.visibility === 'public'">
                <SparklesIcon/> Публичный
            </template>
            <template v-else>
                <EyeOffIcon/> Скрытый
            </template>
        </Button>
        <Button variant="secondary" class="rounded-full">
            <PlusIcon/>
            <p>Добавить</p>
        </Button>
        <Button variant="secondary" class="rounded-full" @click="updating = true">
            <PenIcon/>
            <p>Название и сведения</p>
        </Button>

        <Dialog v-model:open="updating">
            <DialogContent class="w-full max-w-xl sm:max-w-2xl">
                <DialogHeader>
                    <DialogTitle>Изменение сведений</DialogTitle>
                </DialogHeader>
                <form @submit.prevent="onSubmit">
                    <div class="grid grid-cols-2 gap-5">
                        <div class="group relative flex items-center justify-center p-5 border border-dashed rounded-2xl">
                            <Cover class="w-full transition-opacity duration-150 group-hover:opacity-35"/>
                            <PenIcon :class="cn(
                                'transition-opacity duration-150 opacity-0 group-hover:opacity-100',
                                'size-[20%] absolute top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]'
                            )"/>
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
                                <Button variant="secondary" class="bg-blue-600 hover:bg-blue-700" @click="updating = false">
                                    Сохранить
                                </Button>
                            </Field>
                        </FieldGroup>
                    </div>
                </form>
            </DialogContent>
        </Dialog>
    </div>
</template>