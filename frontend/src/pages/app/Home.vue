<script setup lang="ts">
import {Drawer, DrawerContent, DrawerFooter, DrawerHeader, DrawerTitle} from "@/components/ui/drawer";
import {Button} from "@/components/ui/button";

import Player from "@/components/view/app/Player.vue";
import Sidebar from "@/components/view/app/Sidebar.vue";
import Queue from "@/components/view/app/Queue.vue";

import {useHome} from "@/composable/useHome.ts";

const home = useHome();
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
            <Drawer v-model:open="home.openQueue" swipe-direction="right" >
                <DrawerContent class="m-3 flex flex-col h-[calc(100dvh-1.5rem)] max-h-[calc(100dvh-1.5rem)] rounded-2xl">
                    <DrawerHeader>
                        <DrawerTitle class="text-lg">Очередь воспроизведения</DrawerTitle>
                    </DrawerHeader>
                    <Queue class="w-full min-h-0 flex-1"/>
                    <DrawerFooter class="shrink-0">
                        <Button variant="secondary" class="bg-blue-600 hover:bg-blue-700" @click="home.openQueue = false">
                            Готово
                        </Button>
                    </DrawerFooter>
                </DrawerContent>
            </Drawer>
        </div>
        <Player/>
    </div>
</template>
