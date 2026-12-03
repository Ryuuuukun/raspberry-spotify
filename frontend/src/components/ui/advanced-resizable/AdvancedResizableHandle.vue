<script setup lang="ts">
import { ResizableHandle } from '@/components/ui/resizable'

defineProps<{
    hide?: boolean
}>()
</script>

<template>
    <ResizableHandle
        v-if="!hide"
        v-bind="$attrs"
    />
</template>