<script setup lang="ts">
import { computed } from 'vue'
import { ResizablePanel } from '@/components/ui/resizable'

defineOptions({ inheritAttrs: false })

type Rem = `${number}rem`

const props = withDefaults(
    defineProps<{
        size?: Rem
        minSize?: Rem
        maxSize?: Rem
        hide?: boolean
        order: number
    }>(),
    {
        hide: false,
    },
)

const rootFontSize = computed(() => {
    if (typeof window === 'undefined')
        return 16

    return (
        Number.parseFloat(
            getComputedStyle(document.documentElement).fontSize,
        ) || 16
    )
})

function toPx(value?: Rem) {
    if (!value)
        return undefined

    const rem = Number.parseFloat(value)

    if (!Number.isFinite(rem))
        throw new Error(`Invalid rem value: ${value}`)

    return rem * rootFontSize.value
}

const defaultSize = computed(() => toPx(props.size))
const minSize = computed(() => toPx(props.minSize))
const maxSize = computed(() => toPx(props.maxSize))
</script>

<template>
    <ResizablePanel
        v-if="!hide"
        v-bind="$attrs"
        :default-size="defaultSize"
        :min-size="minSize"
        :max-size="maxSize"
        size-unit="px"
        :order="order"
    >
        <slot />
    </ResizablePanel>
</template>