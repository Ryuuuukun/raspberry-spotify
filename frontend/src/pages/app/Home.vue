<script setup lang="ts">
import Player from "@/components/view/app/Player.vue";
import Sidebar from "@/components/view/app/Sidebar.vue";
</script>

<template>
    <div class="flex flex-col w-full h-dvh min-h-0 p-2 bg-black overflow-hidden">
        <div class="flex flex-1 min-h-0 min-w-0 w-full gap-2 overflow-hidden">
            <Sidebar/>
            <div class="w-full h-full rounded-lg bg-muted/30 overflow-hidden">
                <RouterView v-slot="{ Component }">
                    <Transition
                        mode="out-in"
                        enter-active-class="transition-all duration-250 ease-out"
                        leave-active-class="transition-all duration-250 ease-in"
                        enter-from-class="opacity-0 blur-md scale-95"
                        leave-to-class="opacity-0 blur-md scale-105"
                    >
                        <component :is="Component" :key="$route.fullPath"/>
                    </Transition>
                </RouterView>
            </div>
        </div>
        <Player/>
    </div>
</template>
