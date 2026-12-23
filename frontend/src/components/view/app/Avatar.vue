<script setup lang="ts">
import {UserRoundIcon} from '@lucide/vue';
import {cn} from 'cn';

const props = defineProps<{ src?: string }>();
</script>

<template>
    <div class="relative rounded-full aspect-square overflow-hidden">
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
                key="placeholder"
                :class="cn('flex items-center justify-center bg-muted w-full h-full')"
            >
                <slot name="icon">
                    <UserRoundIcon class="size-[40%] opacity-40" />
                </slot>
            </div>

            <img
                v-else
                :key="src"
                class="w-full h-full object-cover"
                :src="src"
                alt=""
            />
        </Transition>
    </div>
</template>
