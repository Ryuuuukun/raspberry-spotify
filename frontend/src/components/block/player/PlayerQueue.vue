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

            </div>
        </DrawerContent>
    </Drawer>
</template>