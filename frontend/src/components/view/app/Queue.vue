<script setup lang="ts">
import {EllipsisIcon, GitBranchMinusIcon, GitPullRequestCreateArrowIcon, ShareIcon, PlusIcon} from "@lucide/vue";
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuSeparator, DropdownMenuSub, DropdownMenuSubTrigger, DropdownMenuSubContent
} from "@/components/ui/dropdown-menu";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";
import ListCard from "@/components/view/app/cards/ListCard.vue";

import {usePlayerStore} from "@/stores/player.ts";

import {computed, ref} from "vue";
import {cn} from "cn";
import AddingPlaylistsContext from "@/components/view/app/context/AddingPlaylistsContext.vue";

const view = ref<'queue' | 'history'>('queue');
const player = usePlayerStore();

const inset = ref<boolean>(false);
const history = computed(() => [...player.history].reverse());
</script>

<template>
    <div class="flex h-full min-h-0 w-90 shrink-0 flex-col rounded-lg bg-background">
        <div class="flex gap-2 px-5 pb-2">
            <Button
                :variant="view === 'queue' ? 'default' : 'secondary'"
                class="w-fit rounded-full"
                @click="view = 'queue'"
            >
                Очередь
            </Button>
            <Button
                :variant="view === 'history' ? 'default' : 'secondary'"
                class="w-fit rounded-full"
                @click="view = 'history'"
            >
                История
            </Button>
        </div>
        <ScrollArea class="relative min-h-0 w-full flex-1 px-2" @scroll="(_, t) => inset = t !== 0">
            <div :class="cn(
                'absolute left-0 top-0 w-full h-10 z-10 pointer-events-none',
                'bg-linear-to-b from-black/50 to-transparent transition-opacity duration-150',
                (inset ? 'opacity-100' : 'opacity-0')
            )"/>
            <AnimateGroup v-if="view === 'queue'" class="relative flex flex-col pb-2">
                <template v-if="player.current">
                    <p class="font-bold text-foreground p-2">Сейчас играет</p>
                    <ListCard
                        type="track"
                        :show-playing="true"
                        :track="player.current"
                        :key="player.current.id"
                    />
                </template>
                <template v-if="player.upcoming.length">
                    <p class="font-bold text-foreground p-2">Далее</p>
                    <ListCard v-for="track in player.upcoming"
                              type="track"
                              :playlist="player.playlist ?? undefined"
                              :track="track"
                              :key="track.id"
                    >
                        <DropdownMenu>
                            <DropdownMenuTrigger>
                                <Button variant="ghost" size="icon-sm" class="rounded-full mr-2">
                                    <EllipsisIcon/>
                                </Button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent side="left" class="w-60 border-none">
                                <DropdownMenuSub>
                                    <DropdownMenuSubTrigger>
                                        <PlusIcon/> Добавить в плейлист
                                    </DropdownMenuSubTrigger>
                                    <DropdownMenuSubContent class="border-none flex flex-col w-60 h-60">
                                        <AddingPlaylistsContext :track="track"/>
                                    </DropdownMenuSubContent>
                                </DropdownMenuSub>
                                <DropdownMenuSeparator/>
                                <DropdownMenuItem @click="player.add(track)">
                                    <GitPullRequestCreateArrowIcon/> Добавить в очередь
                                </DropdownMenuItem>
                                <DropdownMenuItem @click="player.remove(track.id)">
                                    <GitBranchMinusIcon/> Убрать из очереди
                                </DropdownMenuItem>
                                <DropdownMenuSeparator/>
                                <DropdownMenuItem disabled>
                                    <ShareIcon/> Поделиться
                                </DropdownMenuItem>
                            </DropdownMenuContent>
                        </DropdownMenu>
                    </ListCard>
                </template>
            </AnimateGroup>
            <AnimateGroup v-else class="relative flex flex-col pb-2">
                <ListCard v-for="track in history"
                          type="track"
                          :playlist="player.playlist ?? undefined"
                          :track="track"
                          :key="track.id"
                />
            </AnimateGroup>
        </ScrollArea>
    </div>
</template>
