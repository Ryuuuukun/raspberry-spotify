<script setup lang="ts">
import {UserRoundIcon} from '@lucide/vue';

import {ref, watchEffect} from 'vue';
import {cn} from 'cn';

import {client} from "@/api/axios.ts";

const props = defineProps<{ src?: string }>();
const activeSrc = ref<string>();

const isUrl = (val: string) => /^(https?:\/\/|data:|blob:|\/|localhost:8333(\/|$))/.test(val);

watchEffect(async () => {
    const val = props.src?.trim();

    if (!val) {
        activeSrc.value = undefined;
        return;
    }

    if (isUrl(val)) {
        activeSrc.value = val;
        return;
    }

    activeSrc.value = undefined;
    try {
        activeSrc.value = (await client.get('/api/stream/covers/link', {
            params: {
                key: val
            }
        })).data;
    } catch {
        activeSrc.value = undefined;
    }
});
</script>

<template>
    <div
        v-if="!activeSrc"
        :class="cn('flex items-center justify-center bg-muted rounded-full aspect-square')"
    >
        <slot name="icon">
            <UserRoundIcon class="size-[40%] opacity-40" />
        </slot>
    </div>
    <img
        v-else
        class="rounded-full aspect-square object-cover overflow-hidden"
        :src="activeSrc"
        alt=""
        @error="activeSrc = undefined"
    />
</template>
