<script setup>

import {Button} from '@/components/ui/button';
import {Slider} from '@/components/ui/slider';
import {PauseIcon, PlayIcon, SkipBackIcon, SkipForwardIcon} from '@lucide/vue';

import {usePlayer} from "@/composable/usePlayer.ts";
import {onMounted} from "vue";
import backendClient from "@/api/axios.js";

const player = usePlayer();

onMounted(async () => {
    const { data } = await backendClient.get('/api/tracks/my');
    console.log(data);
})

</script>

<template>
    <div class="w-full h-20 grid grid-cols-3 pt-2">
        <div>

        </div>
        <div>
            <div class="flex justify-center gap-2">
                <Button class="rounded-full opacity-70 hover:opacity-100" variant="ghost" size="icon">
                    <SkipBackIcon fill="white"/>
                </Button>
                <Button class="rounded-full" size="icon" @click="player.toggle()">
                    <PauseIcon v-if="player.isPlaying.value" fill/>
                    <PlayIcon v-else fill/>
                </Button>
                <Button class="rounded-full opacity-70 hover:opacity-100" variant="ghost" size="icon">
                    <SkipForwardIcon fill="white"/>
                </Button>
            </div>
            <div class="flex gap-2">
                <p class="text-sm">0:00</p>
                <Slider />
                <p class="text-sm">3:00</p>
            </div>
        </div>
        <div>

        </div>
    </div>
</template>
