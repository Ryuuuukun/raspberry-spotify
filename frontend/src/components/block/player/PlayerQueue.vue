<script setup>
import {Drawer, DrawerContent, DrawerHeader, DrawerTitle, DrawerTrigger} from "@/components/ui/drawer";
import {usePlayerStore} from "@/stores/player.ts";

const player = usePlayerStore();
</script>

<template>
    <Drawer swipe-direction="right">
        <DrawerTrigger as-child>
            <slot/>
        </DrawerTrigger>
        <DrawerContent>
            <DrawerHeader>
                <DrawerTitle>Очередь</DrawerTitle>
            </DrawerHeader>
            <div class="p-4">
                <p class="text-lg font-bold">Сейчас играет</p>

                <p class="text-lg font-bold">Далее</p>
            </div>
        </DrawerContent>
    </Drawer>
</template>