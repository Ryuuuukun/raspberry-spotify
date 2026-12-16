<script setup lang="ts">
import {EyeOffIcon, PenIcon, PlusIcon, SparklesIcon, SearchIcon, CirclePlusIcon, XIcon} from "@lucide/vue";
import {Drawer, DrawerContent, DrawerFooter, DrawerHeader, DrawerTitle} from "@/components/ui/drawer";
import {Dialog, DialogContent, DialogHeader, DialogTitle} from "@/components/ui/dialog";
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {Field, FieldGroup, FieldLabel} from "@/components/ui/field";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Textarea} from "@/components/ui/textarea";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";

//CheckIcon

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
import type {Track} from "@/types/track.ts";
import {useTrack} from "@/api/services/track.ts";
import type {Pageable} from "@/types/page.ts";
import {usePageable} from "@/composable/usePageable.ts";
import {client} from "@/api/axios.ts";

const tagService = useTag();
const genreService = useGenre();
const trackService = useTrack();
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

const fileCoverInput = ref<HTMLInputElement | null>(null);
const cover = ref<File | null>(null);
const previewCover = ref<string | undefined>(undefined);

const adding = ref(false);
const updating = ref(false);
watch(updating, value => {
    if (value) {
        onClearCover();
        title.value = model.value.title;
        description.value = model.value.description;
        selectedTags.value = model.value.tags;
        selectedGenres.value = model.value.genres;
    }
});

const AddingTypes = [
    {
        label: 'Мои композиции',
        value: 'tracks-my',
        fetch: async (pageable: Pageable) =>
            (await trackService.my(pageable))
    }
];
const addingType = ref(AddingTypes[0]);
const tracks = usePageable<Track>(addingType.value.fetch);

onMounted(async () => {
    await tracks.more();
    tags.value = await tagService.all();
    genres.value = await genreService.all();
});

const onSubmit = handleSubmit(async values => {
    try {
        const coverKey = cover.value ? await onUploadCover() : null;

        model.value = await playlistService.update(model.value.id, {
            title: values.title,
            description: values.description ?? '',

            coverArt: coverKey,

            tagIds: selectedTags.value.map(e => e.id),
            genreIds: selectedGenres.value.map(e => e.id)
        });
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

async function onUpdateVisibility() {
    try {
        model.value = await playlistService.update(model.value.id, {
            visibility: model.value.visibility === 'public' ? 'private' : 'public'
        });
    } catch (e) {
        console.error(e);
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
        <Button variant="secondary" class="rounded-full" @click="adding = true">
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
                            <Cover
                                class="w-full transition-opacity duration-150 group-hover:opacity-35"
                                :src="previewCover ?? model.coverArt"
                                @click="onCoverPicker"
                            />
                            <PenIcon :class="cn(
                                    'transition-opacity duration-150 opacity-0 group-hover:opacity-100 pointer-events-none',
                                    'size-[20%] absolute top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]'
                                )"
                            />
                            <Button variant="ghost" size="icon" @click="onClearCover"
                                    :class="cn(
                                        'absolute right-7 top-8 rounded-full hover:bg-muted/25',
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
                                <Button variant="secondary" class="bg-blue-600 hover:bg-blue-700" @click="updating = false">
                                    Сохранить
                                </Button>
                            </Field>
                        </FieldGroup>
                    </div>
                </form>
            </DialogContent>
        </Dialog>
        <Drawer v-model:open="adding" swipe-direction="right">
            <DrawerContent class="m-3 rounded-2xl flex flex-col max-h-[calc(100vh-1.5rem)]">
                <DrawerHeader>
                    <DrawerTitle class="text-lg">Добавление композиций</DrawerTitle>
                </DrawerHeader>

                <div class="flex flex-col flex-1 min-h-0 w-full space-y-3">
                    <div class="px-5">
                        <InputGroup class="rounded-full">
                            <InputGroupAddon>
                                <SearchIcon/>
                            </InputGroupAddon>
                            <InputGroupInput placeholder="Поиск"/>
                        </InputGroup>
                    </div>

                    <div class="flex gap-2 mx-5">
                        <template v-for="type in AddingTypes" :key="type.value">
                            <Button :variant="type.value === addingType.value ? 'default' : 'secondary'" class="rounded-full">
                                {{ type.label }}
                            </Button>
                        </template>
                    </div>

                    <ScrollArea class="w-full flex-1 min-h-0" @update="tracks.more">
                        <div class="px-2">
                            <div
                                v-for="track in tracks.items.value"
                                :key="track.id"
                                :class="cn(
                                    'group flex items-center gap-3 p-2',
                                    'rounded-md hover:bg-muted/50'
                                )"
                            >
                                <Cover class="size-12 shrink-0 rounded-sm"/>
                                <div class="w-full">
                                    <p class="truncate">{{ track.title }}</p>
                                    <p class="text-sm text-muted-foreground truncate">{{ track.author.username }}</p>
                                </div>
                                <div class="opacity-0 group-hover:opacity-100">
                                    <Button variant="ghost" size="icon-sm" class="rounded-full">
                                        <CirclePlusIcon/>
                                    </Button>
    <!--                                <Button variant="default" size="icon-sm" class="rounded-full">-->
    <!--                                    <CheckIcon/>-->
    <!--                                </Button>-->
                                </div>
                            </div>
                        </div>
                    </ScrollArea>
                </div>

                <DrawerFooter class="shrink-0">
                    <Button variant="secondary" class="bg-blue-600 hover:bg-blue-700" @click="adding = false">
                        Готово
                    </Button>
                </DrawerFooter>
            </DrawerContent>
        </Drawer>
    </div>
</template>