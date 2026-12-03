<script setup lang="ts">
import { ResizablePanelGroup } from '@/components/ui/resizable'

defineOptions({ inheritAttrs: false })

withDefaults(
    defineProps<{
        direction?: 'horizontal' | 'vertical'
    }>(),
    {
        direction: 'horizontal',
    },
)
</script>

<template>
    <ResizablePanelGroup
        v-bind="$attrs"
        :direction="direction"
    >
        <slot />
    </ResizablePanelGroup>
</template>