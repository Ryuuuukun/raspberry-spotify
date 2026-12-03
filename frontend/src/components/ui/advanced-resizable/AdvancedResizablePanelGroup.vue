<script setup lang="ts">
import { SplitterGroup } from "reka-ui"
import type { HTMLAttributes } from "vue"
import { cn } from "@/lib/utils"

interface Props {
    direction?: "horizontal" | "vertical"
    id?: string
    autoSaveId?: string
    disabled?: boolean
    class?: HTMLAttributes["class"]
}

const props = withDefaults(defineProps<Props>(), {
    direction: "horizontal",
})

const emit = defineEmits<{
    layout: [sizes: number[]]
}>()
</script>

<template>
    <SplitterGroup
        :id="props.id"
        :direction="props.direction"
        :auto-save-id="props.autoSaveId"
        :disabled="props.disabled"
        class="flex h-full w-full"
        :class="
      cn(
        'data-[orientation=vertical]:flex-col',
        props.class,
      )
    "
        @layout="emit('layout', $event)"
    >
        <slot />
    </SplitterGroup>
</template>