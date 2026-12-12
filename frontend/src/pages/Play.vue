<script setup lang="ts">
import {LibraryIcon, ChevronLeft, EllipsisIcon, UserRound, MicVocal, CircleDot, SearchIcon, EighthNoteIcon} from '@lucide/vue';
import {Empty, EmptyDescription, EmptyMedia, EmptyTitle} from "@/components/ui/empty/index.ts";
import {Tooltip, TooltipContent, TooltipTrigger} from "@/components/ui/tooltip/index.ts";
import {Separator} from "@/components/ui/separator/index.ts";
import {Skeleton} from "@/components/ui/skeleton/index.ts";
import {Button} from "@/components/ui/button/index.ts";

import TrackDropdown from "@/components/block/track/TrackDropdown.vue";
import TransitionSmooth from "@/components/block/animate/TransitionSmooth.vue";

import {usePlay} from "@/composable/usePlay.ts";
import {useHome} from "@/composable/useHome.ts";
import {useRouter} from "vue-router";
import {onMounted, ref} from "vue";
import {usePlayerStore} from "@/stores/player.ts";

const router = useRouter();

const player = usePlayerStore();
const home = useHome();
const play = usePlay();

const canvas  = ref<HTMLCanvasElement | null>(null);
const context = ref<CanvasRenderingContext2D | null>(null);

const Tabs = [
    {
        value: 'album',
        icon: CircleDot,
        tooltip: 'Показывать обложку'
    },
    {
        value: 'artist',
        icon: UserRound,
        tooltip: 'Показывать исполнителя'
    },
    {
        value: 'micro',
        icon: MicVocal,
        tooltip: 'Текст песни'
    }
];
const tab = ref(Tabs[0]);

onMounted(() => {
    if (!canvas.value) return;
    context.value = canvas.value.getContext('2d');

    if (!context.value) return;
    play.set(canvas.value, context.value);
    play.launch();
});
</script>

<template>
    <div class="@container relative flex flex-col w-full h-full">
        <canvas ref="canvas" class="absolute w-full h-full"/>
        <div class="w-full h-16 flex items-center gap-1 px-4 sticky top-0 z-10 bg-linear-to-b from-black/50 to-transparent">
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="ghost"
                        size="icon"
                        class="rounded-full opacity-50 hover:opacity-100 hover:bg-muted-foreground/30"
                        @click="router.back()"
                    >
                        <ChevronLeft/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent align="start" side="bottom" class="bg-muted-foreground/30">
                    <p class="text-accent-foreground">Вернуться обратно</p>
                </TooltipContent>
            </Tooltip>
            <Separator orientation="vertical" class="max-h-6 border-l-2 mx-2 bg-gray-100/5"/>
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="ghost"
                        size="icon"
                        class="rounded-full opacity-50 hover:opacity-100 hover:bg-muted-foreground/30"
                        :class="{ 'bg-muted-foreground/30 opacity-100': !home.hideLibrary.value }"
                        @click="home.hideLibrary.value = !home.hideLibrary.value"
                    >
                        <LibraryIcon/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="bg-muted-foreground/30">
                    <p class="text-accent-foreground">Открыть библиотеку</p>
                </TooltipContent>
            </Tooltip>
            <Tooltip>
                <TooltipTrigger>
                    <Button
                        variant="ghost"
                        size="icon"
                        class="rounded-full opacity-50 hover:opacity-100 hover:bg-muted-foreground/30"
                    >
                        <SearchIcon/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="bg-muted-foreground/30">
                    <p class="text-accent-foreground">Поиск</p>
                </TooltipContent>
            </Tooltip>

            <div class="w-full"></div>

            <Tooltip v-for="item in Tabs">
                <TooltipTrigger>
                    <Button
                        variant="ghost"
                        size="icon"
                        class="rounded-full opacity-50 hover:opacity-100 hover:bg-muted-foreground/30"
                        :class="{ 'bg-muted-foreground/30 opacity-100': (item.value === tab.value) }"
                        @click="tab = item"
                    >
                        <component :is="item.icon"/>
                    </Button>
                </TooltipTrigger>
                <TooltipContent side="bottom" class="bg-muted-foreground/30">
                    <p class="text-accent-foreground">{{ item.tooltip }}</p>
                </TooltipContent>
            </Tooltip>
            <Separator orientation="vertical" class="max-h-6 border-l-2 mx-2 bg-gray-100/5"/>
            <TrackDropdown :disabled="!player.current">
                <Tooltip :disabled="!player.current">
                    <TooltipTrigger>
                        <Button
                            variant="ghost"
                            size="icon"
                            class="rounded-full opacity-50 hover:opacity-100 hover:bg-muted-foreground/30"
                            :disabled="!player.current"
                        >
                            <EllipsisIcon/>
                        </Button>
                    </TooltipTrigger>
                    <TooltipContent align="end" side="bottom" class="bg-muted-foreground/30">
                        <p class="text-accent-foreground">Открыть контекстное меню</p>
                    </TooltipContent>
                </Tooltip>
            </TrackDropdown>
        </div>
        <div class="relative w-full h-full">
            <TransitionSmooth>
                <Empty v-if="!player.current" class="absolute left-[50%] top-[40%] translate-x-[-50%] translate-y-[-50%]">
                    <EmptyMedia variant="icon" class="size-14 bg-muted-foreground/20">
                        <EighthNoteIcon/>
                    </EmptyMedia>
                    <EmptyTitle>Ничего не проигрывается</EmptyTitle>
                    <EmptyDescription>Включите что-нибудь из вашей медиатеки</EmptyDescription>
                </Empty>
                <Skeleton v-if="player.current" class="w-[30cqw] h-[30cqw] rounded-3xl absolute left-[50%] top-[40%] translate-x-[-50%] translate-y-[-50%]"/>
            </TransitionSmooth>
            <div class="absolute left-[50%] bottom-10 translate-x-[-50%] text-center">
                <p class="text-2xl font-bold text-blue-100">{{ player.current?.title }}</p>
                <p class="text-lg text-blue-100">{{ player.current?.author.username }}</p>
            </div>
        </div>
    </div>
</template>