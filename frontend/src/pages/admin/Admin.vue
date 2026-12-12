<script setup type="ts">
import {Button} from "@/components/ui/button";
import {Separator} from "@/components/ui/separator";
import {ScrollArea} from "@/components/ui/scroll-area";
import {PanelLeftIcon} from "@lucide/vue";
import AdminSidebar from "@/components/view/AdminSidebar.vue";

import {ref} from "vue";

const sidebar = ref(true);
</script>

<template>
    <div class="w-screen h-screen flex gap-2 p-3 bg-muted/20">
        <Transition
            enter-active-class="transition-all duration-300 ease-in-out"
            leave-active-class="transition-all duration-300 ease-in-out"
            enter-from-class="-ml-72 opacity-0"
            enter-to-class="ml-0 opacity-100"
            leave-from-class="ml-0 opacity-100"
            leave-to-class="-ml-72 opacity-0"
        >
            <AdminSidebar v-if="sidebar"/>
        </Transition>
        <div class="w-full h-full flex flex-col rounded-2xl bg-black/75">
            <div class="w-full flex items-center border-b p-2">
                <Button size="icon-sm" variant="ghost" @click="sidebar = !sidebar">
                    <PanelLeftIcon/>
                </Button>
                <Separator orientation="vertical" class="mx-4 max-h-6"/>
                <p class="font-medium text-sm text-muted-foreground">Контент / Жанры и категории</p>
            </div>
            <Separator class="opacity-25"/>
            <ScrollArea class="w-full h-full">
                <RouterView/>
            </ScrollArea>
        </div>
    </div>
</template>
