<script setup lang="ts">
import {TooltipProvider} from '@/components/ui/tooltip';

import {onMounted, onUnmounted} from 'vue';

onMounted(async () => {
    // socket.authTokenProvider = async () => {
    //     if (!authStore.isAuthenticated || !authStore.keycloak) {
    //         return null;
    //     }
    //
    //     try {
    //         const refreshed = await authStore.keycloak.updateToken(30);
    //         if (refreshed) {
    //             authStore.token = authStore.keycloak.token;
    //         }
    //
    //         return authStore.token;
    //     } catch (e) {
    //         console.error('Failed to refresh Keycloak token for WebSocket', e);
    //         return null;
    //     }
    // };
    // await socket.connect();
});

onUnmounted(async () => {
    // await socket.disconnect();
});
</script>

<template>
    <TooltipProvider>
        <RouterView/>
    </TooltipProvider>
</template>
