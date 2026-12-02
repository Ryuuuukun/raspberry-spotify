<script setup>
import {Skeleton} from "@/components/ui/skeleton/index.ts";

const props = defineProps({
    track: {
        type: Object,
        required: false
    }
});
</script>

<template>
    <div class="flex p-1 rounded-2xl gap-2 hover:bg-muted/25">
        <Skeleton class="size-12"/>
        <div>
            <p class="text-md font-medium">{{ track.title }}</p>
            <p class="text-sm text-muted-foreground">{{ track.uploadedByUsername }}</p>
        </div>
    </div>
</template>

<style scoped>

</style>