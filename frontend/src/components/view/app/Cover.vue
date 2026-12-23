<script setup lang="ts">
import {CircleDotIcon} from '@lucide/vue';

import {cn} from 'cn';

const props = defineProps<{ src?: string }>();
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
            v-if="!src"
            :class="cn('flex items-center justify-center bg-muted rounded-lg aspect-square')"
        >
            <slot name="icon">
                <CircleDotIcon class="size-[40%] opacity-40" />
            </slot>
        </div>
        <img
            v-else
            class="rounded-lg aspect-square object-cover overflow-hidden"
            :src="src"
            alt=""
        />
    </Transition>
</template>
