<script setup>
import {
    BellIcon, LayoutGridIcon,
    LibraryIcon,
    LogOutIcon, Maximize2Icon,
    Minimize2Icon,
    MinusIcon, Music2Icon, Music3Icon, MusicIcon, PlayIcon,
    PlusIcon, RepeatIcon,
    SearchIcon, SettingsIcon,
    ShirtIcon, ShuffleIcon,
    SkipBackIcon, SkipForwardIcon,
    UserIcon, UserRoundIcon, UsersIcon
} from '@lucide/vue';

import { DropdownMenu, DropdownMenuTrigger, DropdownMenuContent, DropdownMenuLabel, DropdownMenuGroup, DropdownMenuItem, DropdownMenuShortcut } from '@/components/ui/dropdown-menu';
import { ResizableHandle, ResizablePanel, ResizablePanelGroup } from '@/components/ui/resizable';
import { InputGroup, InputGroupAddon, InputGroupInput } from '@/components/ui/input-group'
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';

import { Skeleton } from '@/components/ui/skeleton';
import { Slider } from '@/components/ui/slider';
import { Toggle } from '@/components/ui/toggle';
import { Button } from '@/components/ui/button';

import { useAuthStore } from '../stores/auth.js';
import { useRouter } from 'vue-router';
import { onMounted, onUnmounted, ref } from 'vue';
import { useMounted } from '@vueuse/core';
import backendClient from '@/api/axios.js';
import { ContextMenu, ContextMenuContent, ContextMenuTrigger } from '@/components/ui/context-menu/index.js';

import { usePlaylists } from '@/api/services/playlists.js';

import LibraryView from './LibraryView.vue';
import PlayerView from './PlayerView.vue';

const router = useRouter();
const authStore = useAuthStore();
const playlists = usePlaylists();

const isLibraryCollapsed = ref(false);
const expandedLibrary = ref(false);

async function handleCreatePlaylist() {
    const playlistCreateRequest = {
        title: 'Новый плейлист'
    };

    try {
        await playlists.create(playlistCreateRequest);
        await library.load(true);
    } catch (e) {
        console.log(e);
    }
}
</script>

<template>
    <div class="flex flex-col w-full h-screen p-2 bg-black">
        <ResizablePanelGroup direction="horizontal" class="gap-1">
<!--            <ResizablePanel-->
<!--                :default-size="30"-->
<!--                :min-size="25"-->
<!--                :max-size="40"-->
<!--                :collapsed-size="6"-->
<!--                collapsible-->
<!--                class="rounded-lg bg-background"-->
<!--                :class="{ 'min-w-20': isLibraryCollapsed, 'max-w-20': isLibraryCollapsed }"-->
<!--                @collapse="isLibraryCollapsed = true"-->
<!--                @expand="isLibraryCollapsed = false"-->
<!--            >-->
<!--                <LibraryView-->
<!--                    :collapsed="isLibraryCollapsed"-->
<!--                    @expand="expandedLibrary = !expandedLibrary"-->
<!--                />-->
<!--            </ResizablePanel>-->
<!--            <ResizableHandle class="opacity-0"></ResizableHandle>-->
            <ResizablePanel v-if="!expandedLibrary" class="rounded-lg bg-background">
                <RouterView/>
            </ResizablePanel>
            <!-- <ResizableHandle class="opacity-0"></ResizableHandle> -->
            <!-- <ResizablePanel
                :default-size="0"
                :max-size="30"
                class="rounded-lg bg-background"
            >

            </ResizablePanel> -->
        </ResizablePanelGroup>
        <PlayerView/>
    </div>
</template>
