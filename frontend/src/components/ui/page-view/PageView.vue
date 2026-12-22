<script setup>
import ScrollArea from '../scroll-area/ScrollArea.vue';

import {ref} from 'vue';

const emits = defineEmits(['more']);
const props = defineProps({
    showBackArrow: {
        type: Boolean,
        default: true
    },
    showArrows: {
        type: Boolean,
        default: true
    },
    headerColor: {
        type: String,
        default: '#151515'
    },
    contentClass: {
        type: String,
        default: ''
    },
    title: {
        type: String,
        default: ''
    }
});

const opacity = ref(0);
</script>

<template>
    <ScrollArea class="w-full h-full" @scroll="(_, top) => opacity = Math.min(1, top / 200)" @update="$emit('more')">
        <div class="w-full h-16 flex items-center gap-2 px-4 absolute top-0 z-20 bg-(--bg-color)"
             :class="{ 'pointer-events-none invisible': opacity <= 10e-5 }"
             :style="{
                opacity,
                '--bg-color': headerColor
             }"
        >
            <slot name="header"/>
        </div>
        <div :class="contentClass">
            <slot/>
        </div>
    </ScrollArea>
</template>
