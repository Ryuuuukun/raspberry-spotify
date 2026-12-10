<script setup>
import {Skeleton} from "@/components/ui/skeleton/index.ts";
import {Button} from "@/components/ui/button/index.ts";
import {Trash} from '@lucide/vue';
import backendClient from "@/api/axios.js";

const props = defineProps({
    track: {
        type: Object,
        required: false
    }
});

async function onDeleteTrack() {
    await backendClient.delete(`/api/tracks/${props.track.id}`);
}
</script>

<template>
    <div class="flex items-center p-1 pr-2 rounded-2xl gap-2 hover:bg-muted/25">
        <Skeleton class="min-w-12 h-12"/>
        <div class="w-full">
            <p class="text-md font-medium">{{ track.title }}</p>
            <p class="text-sm text-muted-foreground">{{ track.uploadedByUsername }}</p>
        </div>
<!--        <Button variant="destructive" size="icon" class="bg-red-500/10" @click="onDeleteTrack">-->
<!--            <Trash/>-->
<!--        </Button>-->
    </div>
</template>

<style scoped>

</style>