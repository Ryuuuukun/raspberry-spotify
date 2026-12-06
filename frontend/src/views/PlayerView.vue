<script setup lang="ts">
import {
    PauseIcon,
    PlayIcon,
    SkipBackIcon,
    SkipForwardIcon,
    ShuffleIcon,
    RepeatIcon,
    Repeat1Icon,
    ExpandIcon,
    Volume2Icon,
    VolumeOffIcon,
    TextAlignJustifyIcon
} from '@lucide/vue';

import {Skeleton} from '@/components/ui/skeleton/index.ts';
import {Button} from '@/components/ui/button';
import {DynamicSlider} from "@/components/ui/slider/index.ts";

import {usePlayerStore} from '@/stores/player.ts';

import PlayerQueue from "@/components/block/player/PlayerQueue.vue";

import {useRouter} from "vue-router";
import {onMounted, onUnmounted, computed, ref} from 'vue';

import client from "@/api/axios.ts";

const player = usePlayerStore();
const router = useRouter();

const hide = ref(false);
let timer: number | null = null;

onMounted(async () => {
    try {
        const { data } = await client.get('/api/tracks/my');
        player.queue = data;
    } catch (error) {
        console.error('Failed to load tracks', error);
    }

    window.addEventListener('mousemove', onMouseMove, { passive: true });
    window.addEventListener('mouseleave', onMouseLeave, { passive: true });

    onMouseMove();
});

onUnmounted(() => {
    window.removeEventListener('mousemove', onMouseMove);
    window.removeEventListener('mouseleave', onMouseLeave);

    clearHideTimer();
});

function clearHideTimer() {
    if (timer) {
        clearTimeout(timer);
        timer = null;
    }
}

function onMouseMove(event?: MouseEvent) {
    clearHideTimer();
    if (event && event.clientY < window.innerHeight - 100) {
        timer = setTimeout(() => {
            hide.value = true;
        }, 2000);
    } else {
        hide.value = false;
    }
}

function onMouseLeave() {
    clearHideTimer();
    timer = setTimeout(() => {
        hide.value = true;
    }, 2000);
}

function toFormatTime(seconds: number) {
    if (!seconds || Number.isNaN(seconds)) return '0:00';

    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = Math.floor(seconds % 60);

    return `${minutes}:${String(remainingSeconds).padStart(2, '0')}`;
}

const time = computed(() => toFormatTime(player.time));
const duration = computed(() => toFormatTime(player.duration));
</script>

<template>
    <Transition
        enter-active-class="transition-[grid-template-rows,opacity,filter] duration-400 ease-[cubic-bezier(0.25,1,0.5,1)]"
        leave-active-class="transition-[grid-template-rows,opacity,filter] duration-400 ease-[cubic-bezier(0.4,0,0.2,1)]"
        enter-from-class="grid-rows-[0fr] opacity-0 blur-2xl"
        enter-to-class="grid-rows-[1fr] opacity-100 blur-none"
        leave-from-class="grid-rows-[1fr] opacity-100 blur-none"
        leave-to-class="grid-rows-[0fr] opacity-0 blur-sm"
    >
        <div v-if="!hide" class="grid w-full">
            <div class="overflow-hidden">
                <div class="w-full h-20 grid grid-cols-3 pt-2">
                    <div class="flex items-center gap-4 p-1">
                        <Skeleton class="h-full aspect-square" />
                        <div>
                            <p v-if="player.current" class="text-md font-medium">
                                {{ player.current.title }}
                            </p>
                            <Skeleton v-else class="h-3 w-24 mb-2" />

                            <Button
                                class="p-0 h-fit"
                                v-if="player.current"
                                variant="link"
                            >
                                <p class="text-sm text-muted-foreground">
                                    {{ player.current.author.username }}
                                </p>
                            </Button>
                            <Skeleton v-else class="h-3 w-16" />
                        </div>
                    </div>
                    <div class="flex flex-col">
                        <div class="flex justify-center gap-3">
                            <Button
                                class="rounded-full opacity-70 hover:opacity-100"
                                variant="ghost"
                                size="icon"
                                @click="player.shuffle = !player.shuffle"
                            >
                                <ShuffleIcon :class="{ 'stroke-green-500': player.shuffle }"/>
                            </Button>
                            <Button
                                class="rounded-full opacity-70 hover:opacity-100"
                                variant="ghost"
                                size="icon"
                                @click="player.prev()"
                            >
                                <SkipBackIcon fill="white" />
                            </Button>
                            <Button
                                class="rounded-full"
                                size="icon"
                                @click="player.toggle()"
                            >
                                <PauseIcon v-if="player.isPlaying"/>
                                <PlayIcon v-else/>
                            </Button>
                            <Button
                                class="rounded-full opacity-70 hover:opacity-100"
                                variant="ghost"
                                size="icon"
                                @click="player.next()"
                            >
                                <SkipForwardIcon fill="white" />
                            </Button>
                            <Button
                                class="rounded-full opacity-70 hover:opacity-100"
                                variant="ghost"
                                size="icon"
                                @click="() => {
                                    if (player.repeat === 'none') {
                                        player.repeat = 'all';
                                    } else if (player.repeat === 'all') {
                                        player.repeat = 'one';
                                    } else {
                                        player.repeat = 'none';
                                    }
                                }"
                            >
<!--                                <RepeatIcon v-if="player.repeat === 'none' || player.repeat === 'all'"-->
<!--                                            :class="{ 'stroke-green-500': (player.repeat !== 'none') }"/>-->
<!--                                <Repeat1Icon v-if="player.repeat === 'one'"-->
<!--                                             :class="{ 'stroke-green-500': (player.repeat !== 'none') }"/>-->
                            </Button>
                        </div>
                        <div class="flex h-full items-center gap-4">
                            <p class="text-xs text-muted-foreground">
                                {{ time }}
                            </p>
<!--                            <DynamicSlider-->
<!--                                :model-value="[player.time]"-->
<!--                                :max="player.duration"-->
<!--                                :min="0"-->
<!--                                :step="1"-->
<!--                                @update:model-value="player.setSeek"-->
<!--                            />-->
                            <p class="text-xs text-muted-foreground">
                                {{ duration }}
                            </p>
                        </div>
                    </div>
                    <div class="flex p-2 justify-end items-center">
                        <PlayerQueue>
                            <Button
                                class="rounded-full opacity-70 hover:opacity-100"
                                variant="ghost"
                                size="icon"
                            >
                                <TextAlignJustifyIcon/>
                            </Button>
                        </PlayerQueue>
                        <Button
                            class="rounded-full opacity-70 hover:opacity-100"
                            variant="ghost"
                            size="icon"
                            @click="() => {
                                if (player.volume > 0) {
                                    player.setVolume([0]);
                                } else {
                                    player.setVolume([player.lastvolume]);
                                }
                            }"
                        >
                            <Volume2Icon v-if="player.volume > 0"/>
                            <VolumeOffIcon v-else/>
                        </Button>
<!--                        <DynamicSlider-->
<!--                            :model-value="[player.volume]"-->
<!--                            :min="0"-->
<!--                            :max="1"-->
<!--                            :step="0.01"-->
<!--                            class="w-25 mx-2"-->
<!--                            @update:model-value="player.setVolume"-->
<!--                            @wheel.prevent="player.setVolume([player.volume + ($event.deltaY > 0 ? -0.05 : 0.05)])"-->
<!--                        />-->
                        <Button
                            class="rounded-full opacity-70 hover:opacity-100"
                            variant="ghost"
                            size="icon"
                            @click="router.push({ name: 'Play' })"
                        >
                            <ExpandIcon/>
                        </Button>
                    </div>
                </div>
            </div>
        </div>
    </Transition>
</template>