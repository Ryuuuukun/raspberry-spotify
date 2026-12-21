<script setup lang="ts">
import Cover from "@/components/view/app/Cover.vue";
import Rotate from "@/components/view/app/effect/Rotate.vue";

import {useRoute} from "vue-router";
import {onMounted, ref, watch} from "vue";
import type {Track} from "@/types/track.ts";
import {useTrack} from "@/api/services/track.ts";

const route = useRoute();
watch(() => route.params.id, async value => {
    if (value) {
        onLoad();
    }
});

const trackService = useTrack();
const track = ref<Track | null>(null);

onMounted(() => {
    onLoad();
})

async function onLoad() {
    track.value = await trackService.get(route.params.id as string);
    console.log(track.value);
}
</script>

<template>
    <div class="container w-full h-full flex gap-5 p-20 items-center">
        <Rotate>
            <Cover :src="track?.coverArt" class="h-[30cqw] min-h-30 max-h-80 z-1"/>
        </Rotate>
        <div>
            <p>{{ track?.title }}</p>
            <RouterLink :to="{ name: 'Profile', params: { id: track?.id } }">
                <p>{{ track?.author.username }}</p>
            </RouterLink>
        </div>
    </div>
</template>
