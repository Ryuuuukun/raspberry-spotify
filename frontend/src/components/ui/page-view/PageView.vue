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
    contentClass: {
        type: String,
        default: ''
    },
    title: {
        type: String,
        default: ''
    }
});

const router = useRouter();

const opacity = ref(0);
</script>

<template>
    <ScrollArea class="w-full h-full" @scroll="(_, top) => opacity = Math.min(1, top / 200)">
        <div class="w-full h-16 flex items-center gap-2 px-4 absolute top-0 z-10" :style="{ opacity, backgroundColor: headerColor }">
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
        <div :class="contentClass">
            <slot/>
        </div>
    </ScrollArea>
</template>
