<script setup lang="ts">
import {CircleDotIcon} from '@lucide/vue';
import {cn} from "cn";

const props = withDefaults(
    defineProps<{
        src?: string
    }>(),
    {

    }
);
</script>

<template>
    <div v-if="!src"
        :class="cn(
            'flex items-center justify-center bg-muted rounded-lg aspect-square'
        )"
    >
        <CircleDotIcon class="size-[40%] opacity-40"/>
    </div>
    <img
        v-else
        class="rounded-lg aspect-square object-cover overflow-hidden"
        :src="src"
        alt=""
    />
</template>