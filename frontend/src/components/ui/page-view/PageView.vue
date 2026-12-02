<script setup>
import {ChevronLeft, ChevronRight} from '@lucide/vue';
import {Button} from '../button';

import {computed, ref} from 'vue';

import ScrollArea from '../scroll-area/ScrollArea.vue';
import {useRouter} from "vue-router";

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
    title: {
        type: String,
        default: ''
    }
});

const router = useRouter();

const headerBgOpacity = ref(0);
const headerBg = computed(() => {
    const alpha = Math.round(255 * headerBgOpacity.value)
        .toString(16)
        .padStart(2, '0');

    return `${props.headerColor}${alpha}`;
});
</script>

<template>
    <ScrollArea class="w-full h-full" @scroll="(_, top) => headerBgOpacity = Math.min(1, top / 150)">
        <div class="w-full h-16 flex items-center gap-2 px-4 sticky top-0 z-10" :style="{ background: headerBg }">
            <Button v-if="showArrows || showBackArrow"
                    variant="secondary"
                    size="icon"
                    class="rounded-full bg-muted/50"
                    @click="router.back"
            >
                <ChevronLeft class="size-6"/>
            </Button>
            <Button v-if="showArrows" variant="secondary" size="icon" class="rounded-full bg-muted/50">
                <ChevronRight class="size-6"/>
            </Button>
            <p class="text-md font-medium">{{ props.title }}</p>
        </div>
        <div class="px-10">
            <slot/>
        </div>
    </ScrollArea>
</template>
