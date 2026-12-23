<script setup lang="ts">
import Cover from "@/components/view/app/Cover.vue";
import Rotate from "@/components/view/app/effect/Rotate.vue";

import {useRoute} from "vue-router";
import {onMounted, ref, watch} from "vue";
import type {Track} from "@/types/track.ts";
import {useTrack} from "@/api/services/track.ts";
import {PageView} from "@/components/ui/page-view";
import {cn} from "cn";
import {Badge} from "@/components/ui/badge";
import Avatar from "@/components/view/app/Avatar.vue";
import {getPaletteSync} from "colorthief";

const route = useRoute();
watch(() => route.params.id, async value => {
    if (value) {
        await onLoad();
    }
});

const trackService = useTrack();

const track = ref<Track | null>(null);
const color = ref<string | undefined>(undefined);

onMounted(() => {
    onLoad();
})

async function onLoad() {
    track.value = await trackService.get(route.params.id as string);
    if (track.value) {
        onExtractColors(track.value.coverKey);
    }
}

async function onExtractColors(url: string) {
    try {
        const img = new Image();
        img.crossOrigin = 'Anonymous';
        img.src = url;
        await img.decode();

        const palette = getPaletteSync(img, {colorCount: 10});
        if (!palette || palette.length === 0) return;

        const candidates = palette.map(c => ({
            colorObj: c,
            ...c.hsl()
        }));

        const validBrightness = candidates.filter(c => c.l >= 35 && c.l <= 85);

        validBrightness.sort((a, b) => b.s - a.s);

        const selected = validBrightness[0];

        if (!selected) {
            candidates.sort((a, b) => b.s - a.s);
            const best = candidates[0];
            color.value = `hsl(${Math.round(best.h)}, ${Math.round(best.s)}%, 45%)`;
            return;
        }

        color.value = selected.colorObj.css('rgb');
    } catch (e) {
        console.error(e);
    }
}
</script>

<template>
    <PageView>
        <template #header>
            <p class="text-xl font-bold">{{ track?.title }}</p>
        </template>
        <div
            class="@container relative flex items-end p-5 gap-5 w-full bg-(--bg-color)/25 transition-colors"
            :style="{ '--bg-color': color ?? 'var(--muted)' }"
        >
            <Rotate>
                <Cover
                    :src="track?.coverUrl"
                    :class="cn(
                        'w-[20cqw] min-w-30 max-w-60 z-1',
                        'transition-scale duration-300 ease-in-out hover:scale-105 hover:shadow-2xl'
                    )"
                />
            </Rotate>
            <div class="space-y-5 z-1">
                <div class="space-y-2">
                    <p class="text-sm text-foreground/50">Композиция</p>
                    <p class="lg:text-8xl md:text-6xl text-4xl font-black">{{ track?.title }}</p>
                </div>
                <div class="flex items-center gap-2 pl-1">
                    <Avatar :src="track?.author.avatarUrl" class="size-6"/>
                    <RouterLink :to="{ name: 'Profile', params: { id: track?.author.id } }"
                                class="font-bold text-foreground hover:underline">
                        {{ track?.author.displayName ?? track?.author.username }}
                    </RouterLink>
                    <template v-if="track?.genres?.length !== 0">
                        &bull;
                    </template>
                    <div v-for="genre in track?.genres.slice(0, 3)">
                        <Badge variant="secondary">
                            {{ genre.name }}
                        </Badge>
                    </div>
                </div>
            </div>
            <div :class="cn(
                'absolute w-full h-80 left-0 top-full pointer-events-none transition-[--bg-color]',
                'bg-linear-to-b from-(--bg-color)/15 to-(--bg-color)/0'
            )" :style="{ '--bg-color': color || 'var(--muted)' }"/>
        </div>
    </PageView>
</template>
