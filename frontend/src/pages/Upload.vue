<script setup>
import {PageView} from "@/components/ui/page-view/index.js";
import {EighthNote} from '@lucide/vue';
import {
    Empty,
    EmptyContent,
    EmptyDescription,
    EmptyHeader,
    EmptyMedia,
    EmptyTitle
} from "@/components/ui/empty/index.ts";
import {Input} from "@/components/ui/input/index.ts";
import {Button} from "@/components/ui/button/index.ts";
import {Separator} from "@/components/ui/separator/index.ts";
import {InputGroup, InputGroupTextarea} from "@/components/ui/input-group/index.ts";
import {Field, FieldLabel, FieldLegend} from "@/components/ui/field/index.ts";

import TrackCard from "@/components/block/track/TrackCard.vue";

import {useRouter} from 'vue-router';
import {onMounted, ref} from "vue";

import {toTypedSchema} from "@vee-validate/zod";
import {Form, useForm} from "vee-validate";
import {z} from 'zod';
import backendClient from "@/api/axios.js";

const router = useRouter();

const schema = z.object({
    title: z.string()
        .trim()
        .min(2, 'Название должно содержать минимум 2 символа')
        .max(255, 'Максимум 100 символов'),
    description: z.string()
        .trim()
        .max(255, 'Максимум 100 символов')
        .optional()
        .default(''),
    file: z.custom(file => file instanceof File, 'Выберите аудиофайл'),
});

const {
    defineField,
    handleSubmit,
    errors,
    isSubmitting,
} = useForm({
    validationSchema: toTypedSchema(schema),
    initialValues: {
        title: '',
        description: '',
        file: undefined
    }
});

const [title, titleAttrs] = defineField('title');
const [description, descriptionAttrs] = defineField('description');
const [file] = defineField('file');

const fileInput = ref(null);
const fileUrl = ref(null);

const isUploading = ref(false);
const isProcessing = ref(false);
const uploadError = ref('');

function openFilePicker() {
    fileInput.value?.click();
}

function handleFileChange(event) {
    const selected = event.target.files?.[0];

    uploadError.value = '';
    fileUrl.value = null;

    if (selected) {
        file.value = selected;
    } else {
        file.value = undefined;
    }
}

function removeFile() {
    file.value = undefined;
    fileUrl.value = null;
    uploadError.value = '';

    if (fileInput.value) {
        fileInput.value.value = '';
    }
}

async function uploadFile() {
    if (!file.value) {
        throw new Error('Файл не выбран');
    }

    const formData = new FormData();
    formData.append("file", file.value);

    isUploading.value = true;

    try {
        const linkResponse = await backendClient.get('/api/stream/tracks/upload-link', {
            params: {
                fileName: file.value.name
            }
        });
        const { uploadUrl, fileKey: uploadedFileKey } = linkResponse.data;

        const urlResponse = await fetch(uploadUrl, {
            method: 'PUT',
            body: file.value
        });

        if (!urlResponse.ok) {
            throw new Error('Не удалось загрузить файл в хранилище');
        }

        fileUrl.value = uploadedFileKey;

        return uploadedFileKey;
    } finally {
        isUploading.value = false;
    }
}

function getAudioDuration(file) {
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

const onSubmit = handleSubmit(async (values) => {
    uploadError.value = '';
    isProcessing.value = false;

    try {
        const uploadedFileUrl = fileUrl.value ?? await uploadFile();
        const uploadedDuration = await getAudioDuration(values.file);

        await backendClient.post('/api/tracks', {
            title: values.title,
            description: values.description,
            fileKey: uploadedFileUrl,
            durationMs: uploadedDuration
        });
    } catch (error) {
        console.error(error);

        uploadError.value =
            error.response?.data?.message ??
            error.message ??
            'Не удалось создать композицию';
    } finally {
        isProcessing.value = false;
    }
});

const tracks = ref([]);

onMounted(async () => {
    const { data } = await backendClient.get('/api/tracks/my');
    tracks.value = data;
});

</script>

<template>
    <PageView :show-arrows="false" title="Загрузить композицию">
        <Form class="grid grid-cols-2 gap-5" @submit="onSubmit">
            <Empty class="border border-dashed">
                <EmptyHeader>
                    <EmptyMedia variant="icon">
                        <EighthNote/>
                    </EmptyMedia>
                    <EmptyTitle>Загрузка композиции</EmptyTitle>
                    <EmptyDescription>
                        Поддерживаются файлы только формата .mp3 до 50мб
                    </EmptyDescription>
                </EmptyHeader>
                <EmptyContent>
                    <input
                        ref="fileInput"
                        type="file"
                        accept=".mp3,audio/mpeg"
                        class="hidden"
                        @change="handleFileChange"
                    />
                    <div v-if="file">
                        <div>
                            <p>{{ file.name }}</p>
                        </div>
                    </div>
                    <Button variant="secondary" @click="openFilePicker">
                        Выбрать файл
                    </Button>
                    <p v-if="errors.file" class="text-sm text-destructive">{{ errors.file }}</p>
                    <p v-if="uploadError" class="text-sm text-destructive">{{ uploadError }}</p>
                </EmptyContent>
            </Empty>
            <Field>
                <FieldLegend>Информация о композиции</FieldLegend>

                <FieldLabel>Название</FieldLabel>
                <Input
                    v-model="title"
                    v-bind="titleAttrs"
                    placeholder="Название..."/>
                <p v-if="errors.title" class="text-sm text-destructive">{{ errors.title }}</p>

                <FieldLabel>Описание</FieldLabel>
                <InputGroup>
                    <InputGroupTextarea
                        v-model="description"
                        v-bind="descriptionAttrs"
                        placeholder="Описание..."/>
                </InputGroup>
                <p v-if="errors.description" class="text-sm text-destructive">{{ errors.description }}</p>
                <Button type="submit" :disabled="isSubmitting || isUploading || isProcessing">
                    {{
                        isUploading ?
                            'Загрузка файла' :
                            isProcessing ?
                                'Создание композиции...' :
                                'Загрузить трек'
                    }}
                </Button>
            </Field>
        </Form>
        <Separator class="my-5"/>
        <div>
            <p class="text-lg font-bold">Загруженные композиции</p>
            <div class="py-2">

            </div>
            <TrackCard
                v-for="item in tracks"
                :track="item"
            />
        </div>
    </PageView>
</template>
