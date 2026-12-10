<script setup lang="ts">
import {ResizableHandle, ResizablePanel, ResizablePanelGroup} from '@/components/ui/resizable/index.ts';

import Library from "@/components/view/app/library/Library.vue";
import Player from "@/components/view/app/Player.vue";

import {useHome} from "@/composable/useHome.ts";
import {ref} from 'vue';

const home = useHome();

const libraryCollapsed = ref(false);
const expandedLibrary = ref(false);
</script>

<template>
    <div class="flex flex-col w-full h-screen p-2 bg-black">
        <ResizablePanelGroup direction="horizontal" class="gap-1">
            <ResizablePanel
                v-if="!home.hideLibrary.value"
                :default-size="30"
                :min-size="25"
                :max-size="40"
                :collapsed-size="6"
                collapsible
                class="rounded-lg bg-background"
                :class="{ 'min-w-20': libraryCollapsed, 'max-w-20': libraryCollapsed }"
                @collapse="libraryCollapsed = true"
                @expand="libraryCollapsed = false"
            >
                <Library :collapsed="libraryCollapsed"/>
            </ResizablePanel>
            <ResizableHandle
                v-if="!home.hideLibrary.value"
                class="opacity-0"
            />
            <ResizablePanel v-if="!expandedLibrary" class="rounded-lg bg-background">
                <RouterView/>
            </ResizablePanel>
        </ResizablePanelGroup>
        <Player/>
    </div>
</template>
