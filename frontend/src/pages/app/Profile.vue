<script setup lang="ts">
import {SparklesIcon, EyeOffIcon, PenIcon, UserRoundPlusIcon} from '@lucide/vue';
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";

import ProfileEdit from "@/components/view/app/dialog/ProfileEdit.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import type {User} from "@/types/user.ts";

import {useAuthStore} from "@/stores/auth.ts";
import {useUser} from "@/api/services/users.ts";

import {onMounted, ref, watch} from "vue";
import {getPaletteSync} from "colorthief";
import {useRoute} from "vue-router";
import {cn} from "cn";
import {Dialog, DialogContent, DialogHeader, DialogTitle} from "@/components/ui/dialog";
import {client} from "@/api/axios.ts";

const userService = useUser();
const route = useRoute();
const auth = useAuthStore();

const user = ref<User | null>(null);
const subscribe = ref(false);
const me = ref(false);


const editing = ref(false);
const color = ref<string | undefined>(undefined);

watch(() => route.params.id, onUpdatePage);

watch(() => user.value, async value => {
    if (value && value.avatarUrl) {
        await onExtractColors(value.avatarUrl);
    }
});

onMounted(onUpdatePage);

async function onUpdatePage() {
    user.value = await userService.get(route.params.id as string);
    me.value = user.value.keycloakId === auth.user?.id;
    try {
        subscribe.value = (await client.get(`/api/library/${user.value.id}`)).data;
    } catch (e) {
        subscribe.value = false;
    }
}

async function onChangePrivacy() {
    if (user.value && me.value) {
        user.value = await userService.updateMe({
            isPrivate: !user.value.isPrivate
        });
    }
}

async function onExtractColors(url: string) {
    try {
        const img = new Image();
        img.crossOrigin = 'Anonymous';
        img.src = url;
        await img.decode();

        const palette = getPaletteSync(img, { colorCount: 10 });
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

async function onChangeSubscribe() {
    if (user.value && !me.value) {
        if (subscribe.value) {
            await client.delete(`/api/library/artist/${user.value.id}`);
            subscribe.value = false;
        } else {
            await client.post(`/api/library/artist/${user.value.id}`);
            subscribe.value = true;
        }
    }
}
</script>

<template>
    <PageView>
        <template #header>
            <p class="text-xl font-bold">{{ user?.displayName ?? user?.username }}</p>
        </template>
        <div
            class="@container relative flex items-end p-5 gap-5 w-full bg-(--bg-color)/25 transition-colors"
            :style="{ '--bg-color': color ?? 'var(--muted)' }"
        >
            <Avatar
                :src="user?.avatarUrl"
                :class="cn(
                    'w-[20cqw] min-w-30 max-w-60',
                    'transition-scale duration-300 ease-in-out hover:scale-105 hover:shadow-2xl'
                )"
            />
            <div class="lg:pb-10 pb-4">
                <p class="text-sm text-muted-foreground">Профиль</p>
                <p class="lg:text-8xl md:text-6xl text-4xl font-black">{{ user?.displayName ?? user?.username }}</p>
                <p class="text-sm text-muted-foreground pt-2">{{ user?.bio }}</p>
            </div>
            <div :class="cn(
                'absolute w-full h-80 left-0 top-full pointer-events-none transition-[--bg-color]',
                'bg-linear-to-b from-(--bg-color)/15 to-(--bg-color)/0'
            )" :style="{ '--bg-color': color || 'var(--muted)' }"/>
        </div>
        <div v-if="user && me" class="flex items-center gap-3 p-5">
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="secondary"
                        :class="cn(
                            'rounded-full',
                            (!user.isPrivate) && 'bg-blue-600 hover:bg-blue-700'
                        )"
                        @click="onChangePrivacy"
                    >
                        <template v-if="user.isPrivate">
                            <EyeOffIcon/> Скрытый
                        </template>
                        <template v-else>
                            <SparklesIcon/> Публичный
                        </template>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    {{ user.isPrivate ? 'Сделать публичным' : 'Сделать приватным' }}
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="secondary"
                        class="rounded-full"
                        @click="editing = true"
                    >
                        <PenIcon/> Сведения
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    Изменить аватар, никнейм
                </TooltipContent>
            </Tooltip>
            <Dialog v-model:open="editing">
                <DialogContent class="rounded-3xl w-full max-w-xl sm:max-w-2xl border-none">
                    <DialogHeader>
                        <DialogTitle>Изменение сведений</DialogTitle>
                    </DialogHeader>
                    <ProfileEdit
                        v-model:open="editing"
                        v-model:profile="user"
                    />
                </DialogContent>
            </Dialog>
        </div>
        <div v-else-if="user" class="flex items-center gap-3 p-5">
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="secondary"
                        :class="cn(
                            'rounded-full',
                            subscribe && 'bg-blue-600 hover:bg-blue-700'
                        )"
                        @click="onChangeSubscribe"
                    >
                        <template v-if="subscribe">
                            <SparklesIcon/> Подписаны
                        </template>
                        <template v-else>
                            <UserRoundPlusIcon/> Подписаться
                        </template>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                    {{ subscribe ? 'Отписаться от ' + (user.displayName ?? user.username) : 'Подписаться на ' + (user.displayName ?? user.username) }}
                </TooltipContent>
            </Tooltip>
        </div>
    </PageView>
</template>
