<script setup lang="ts">
import {PenIcon, XIcon} from '@lucide/vue';
import {Field, FieldGroup, FieldLabel} from "@/components/ui/field";
import {Textarea} from "@/components/ui/textarea";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";

import type {User} from "@/types/user.ts";

import Avatar from "@/components/view/app/Avatar.vue";

import {toTypedSchema} from "@vee-validate/zod";
import {useUser} from "@/api/services/users.ts";
import {client} from "@/api/axios.ts";

import {ref, useTemplateRef, watch} from "vue";
import {useForm} from "vee-validate";
import {cn} from "cn";
import {z} from "zod";

const open = defineModel<boolean>('open', { required: true });
const model = defineModel<User>('profile', { required: true });

const userService = useUser();

watch(open, value => {
    if (value) {
        onClearAvatar();
        nickname.value = model.value.displayName ?? model.value.username;
        description.value = model.value.bio ?? '';
        deleteAvatar.value = false;
    }
});

const schema = z.object({
    nickname: z.string().trim()
        .min(2, 'Никнейм должен содержать минимум 2 символа')
        .max(255, 'Никнейм не может быть больше 255 символов'),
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
        nickname:    model.value.displayName ?? model.value.username,
        description: model.value.bio ?? '',
    }
});

const [nickname, nicknameAttr] = defineField('nickname');
const [description, descriptionAttr] = defineField('description');

const fileAvatarInput = useTemplateRef('fileAvatarInput');

const avatar = ref<File | null>(null);
const previewAvatar = ref<string | undefined>(undefined);

const deleteAvatar = ref(false);

const onSubmit = handleSubmit(async values => {
    try {
        const avatarKey = avatar.value ? await onUploadCover() : null;

        model.value = await userService.updateMe({
            displayName: values.nickname,
            bio: values.description,

            avatarKey: avatarKey
        });
    } finally {
        open.value = false;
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
            body: avatar.value
        });

        if (!response.ok) {
            throw new Error('Не удалось загрузить файл в хранилище');
        }

        return key;
    } finally {

    }
}

function onAvatarPicker() {
    fileAvatarInput.value?.click();
}

function onHandleAvatar(event: Event) {
    const select = (event.target as HTMLInputElement).files?.[0];

    if (previewAvatar.value) {
        URL.revokeObjectURL(previewAvatar.value);
    }
    if (select) {
        deleteAvatar.value = false;

        avatar.value = select;
        previewAvatar.value = URL.createObjectURL(select);
    } else {
        avatar.value = null;
        previewAvatar.value = undefined;
    }
}

function onClearAvatar() {
    if (previewAvatar.value) {
        URL.revokeObjectURL(previewAvatar.value);
        avatar.value = null;
        previewAvatar.value = undefined;
    }
}
</script>

<template>
    <form @submit.prevent="onSubmit">
        <div class="grid grid-cols-2 gap-5">
            <div class="group relative flex p-5 items-center justify-center border-dashed border rounded-2xl" @click="onAvatarPicker">
                <Avatar
                    class="w-full transition-filter duration-200 group-hover:brightness-40"
                    :src="previewAvatar ?? (deleteAvatar ? '' : model.avatarUrl)"
                />
                <PenIcon
                    :class="cn(
                                'transition-opacity duration-200 opacity-0 group-hover:opacity-100',
                                'size-[20%] absolute top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]'
                            )"
                />
                <Button variant="ghost" size="icon"
                        :class="cn(
                                'absolute right-2 top-2 rounded-full hover:bg-foreground/25',
                                'transition-opacity duration-150 opacity-0 group-hover:opacity-100'
                            )"
                        @click.stop.prevent="onClearAvatar"
                >
                    <XIcon/>
                </Button>
                <input
                    ref="fileAvatarInput"
                    type="file"
                    accept=".png,.jpg"
                    class="hidden"
                    @change="onHandleAvatar"
                />
            </div>
            <FieldGroup>
                <Field>
                    <FieldLabel>Никнейм</FieldLabel>
                    <Input
                        id="user-nickname"
                        v-model="nickname"
                        v-bind="nicknameAttr"
                    />
                </Field>
                <Field>
                    <FieldLabel>Описание</FieldLabel>
                    <Textarea
                        id="user-bio"
                        class="resize-none"
                        v-model="description"
                        v-bind="descriptionAttr"
                    />
                </Field>
                <div class="min-h-0 flex-1"/>
                <Field>
                    <Button type="submit" variant="secondary" class="bg-blue-600 hover:bg-blue-700">
                        Сохранить
                    </Button>
                </Field>
            </FieldGroup>
        </div>
    </form>
</template>
