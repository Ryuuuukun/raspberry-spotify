<script setup lang="ts">
import {TooltipProvider} from '@/components/ui/tooltip';

import {onMounted, onUnmounted} from 'vue';
import {socket} from "@/api/websocket.ts";

onMounted(async () => {
    await socket.connect();
});

onUnmounted(async () => {
    await socket.disconnect();
});
</script>

<template>
    <TooltipProvider>
        <RouterView/>
    </TooltipProvider>
</template>
