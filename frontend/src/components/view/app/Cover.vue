<script setup lang="ts">
import {CircleDotIcon} from '@lucide/vue';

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
    <Transition
        enter-active-class="transition-all duration-150 ease-out"
        enter-from-class="opacity-0 blur-md scale-95"
        enter-to-class="opacity-100 blur-none scale-100"
        leave-active-class="transition-all duration-150 ease-in"
        leave-from-class="opacity-100 blur-none scale-100"
        leave-to-class="opacity-0 blur-md scale-95"
        mode="out-in"
    >
        <div
            v-if="!activeSrc"
            :class="cn('flex items-center justify-center bg-muted rounded-lg aspect-square')"
        >
            <slot name="icon">
                <CircleDotIcon class="size-[40%] opacity-40" />
            </slot>
        </div>
        <img
            v-else
            class="rounded-lg aspect-square object-cover overflow-hidden"
            :src="activeSrc"
            alt=""
            @error="activeSrc = undefined"
        />
    </Transition>
</template>
