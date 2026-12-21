<script setup lang="ts">
import {useRotate} from "@/composable/useRotate.ts";
import {onMounted, useTemplateRef} from "vue";

const rotate = useRotate();
const element = useTemplateRef('element');

onMounted(() => {
    if (!element.value) return;
    rotate.set(element.value);
});
</script>

<template>
    <div ref="element">
        <slot/>
    </div>
</template>
