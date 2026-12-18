<script setup lang="ts">
import {SearchIcon, XIcon, CirclePlusIcon, EllipsisIcon, PlayIcon} from '@lucide/vue';
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";
import {Badge} from "@/components/ui/badge";

import Cover from "@/components/view/app/Cover.vue";
import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";

import {usePageable} from "@/composable/usePageable.ts";
import {search} from "@/api/axios.ts";

import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import {cn} from "cn";

import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";
import type {Page} from "@/types/page.ts";

type SearchItem = { type: 'track', value: Track } | { type: 'playlist', value: Playlist };

const query = ref('');
const type  = ref<'ALL' | 'TRACKS' | 'PLAYLISTS'>('ALL');
const scope = ref<'OWN' | 'ALL'>('ALL');

watch(() => query.value, async () => await finds.refresh());
watch(() => scope.value, async () => await finds.refresh());

const searching = ref(false);
const searchRef = useTemplateRef('searchRef');

const preview = computed(() => query.value.length > 10 ? query.value.slice(0, 10) + '...' : query.value);

const finds = usePageable<SearchItem>(
    async p => {
        const { playlists: pagePlaylists, tracks: pageTracks } = (await search.get('/api/search', {
            params: {
                q: query.value,
                type: 'ALL',
                scope: scope.value,

                page: p.page,
                size: p.size,
                sort: p.sort
            }
        })).data;

        const playlists = pagePlaylists.content;
        const tracks = pageTracks.content;
        const result: SearchItem[] = [];

        let i = 0;
        let j = 0;

        while (i < playlists.length && j < tracks.length) {
            const rem1 = playlists.length - i;
            const rem2 = tracks.length - j;

            if (Math.random() < rem1 / (rem1 + rem2)) {
                result.push({ type: 'playlist', value: playlists[i++] });
            } else {
                result.push({ type: 'track', value: tracks[j++] });
            }
        }

        while (i < playlists.length) result.push({ type: 'playlist', value: playlists[i++] });
        while (j < tracks.length) result.push({ type: 'track', value: tracks[j++] });

        return {
            content: result,
            page: {
                size:          pagePlaylists.page.size + pagePlaylists.page.size,
                number:        pageTracks.page.number,
                totalElements: pageTracks.page.totalElements + pagePlaylists.page.totalElements,
                totalPages:    Math.max(pageTracks.page.totalPages, pagePlaylists.page.totalPages)
            }
        } as Page<SearchItem>
    },
    {
        page: 0,
        size: 20,
        sort: 'updatedAt,desc'
    }
);

const items = ref<SearchItem[]>([]);

watch(() =>
    [finds.items.value, type.value],
    () => {
        if (type.value === 'ALL') {
            items.value = finds.items.value;
        } else {
            items.value = finds.items.value.filter(e =>
                type.value === 'PLAYLISTS' ? e.type === 'playlist' : e.type === 'track');
        }
    }
);

onMounted(async () => {
    await finds.more();
});


function onFocusSearch() {
    if (searchRef.value) {
        const inputEl = searchRef.value?.$el?.querySelector('input') || searchRef.value?.$el || searchRef.value;
        inputEl?.focus?.();
    }
}

function onDisableSearch(event: any) {
    if (!event.currentTarget.contains(event.relatedTarget)) {
        searching.value = false;
    }
}
</script>

<template>
    <PageView @more="finds.more">
        <template #header>
            <p class="text-xl font-bold">Поиск</p>
        </template>
        <div class="p-5">
            <p class="font-bold text-2xl">Поиск</p>
        </div>
        <div class="px-5 py-2">
            <Transition
                mode="out-in"
                enter-active-class="transition duration-200 ease-out"
                enter-from-class="opacity-0 blur-sm scale-95"
                enter-to-class="opacity-100 blur-none scale-100"
                leave-active-class="transition duration-150 ease-in"
                leave-from-class="opacity-100 blur-none scale-100"
                leave-to-class="opacity-0 blur-sm scale-95"
                @after-enter="onFocusSearch"
            >
                <div v-if="searching" class="w-fit flex gap-2"
                     @keydown.esc="onDisableSearch($event); query = '';"
                     @keydown.enter="onDisableSearch"
                     @focusout="onDisableSearch"
                >
                    <InputGroup class="rounded-full w-100">
                        <InputGroupAddon>
                            <SearchIcon/>
                        </InputGroupAddon>
                        <InputGroupInput v-model="query" ref="searchRef" placeholder="Поиск"/>
                    </InputGroup>
                    <Button variant="secondary" size="icon" class="rounded-full" @click="searching = false">
                        <XIcon/>
                    </Button>
                </div>
                <div v-else class="w-fit flex gap-2">
                    <Button
                        :size="preview ? 'default' : 'icon'"
                        :variant="preview ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="searching = true"
                    >
                        <SearchIcon/> {{ preview }}
                    </Button>
                    <Button v-if="preview" size="icon" class="rounded-full" @click="query = ''">
                        <XIcon/>
                    </Button>
                    <Button
                        :variant="scope === 'ALL' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="scope = 'ALL'"
                    >
                        Глобальный
                    </Button>
                    <Button
                        :variant="scope === 'OWN' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="scope = 'OWN'"
                    >
                        Моя медиатека
                    </Button>
                    <Button
                        :variant="type === 'ALL' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="type = 'ALL'"
                    >
                        Все
                    </Button>
                    <Button
                        :variant="type === 'TRACKS' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="type = 'TRACKS'"
                    >
                        Композиции
                    </Button>
                    <Button
                        :variant="type === 'PLAYLISTS' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="type = 'PLAYLISTS'"
                    >
                        Плейлисты
                    </Button>
                </div>
            </Transition>
        </div>
        <AnimateGroup class="relative w-full min-w-0 p-3">
            <RouterLink
                v-for="item in items"
                :key="item.value.id"
                :to="{ name: (item.type === 'track' ? 'Track' : 'Playlist'), params: { id: item.value.id } }"
                :class="cn(
                    'group w-full flex p-1 pr-3 gap-2 items-center',
                    'rounded-lg hover:bg-muted/50'
                )"
            >
                <div class="group/cover relative shrink-0 size-14" @click.prevent="() => { }">
                    <Cover
                        :src="item.value.coverArt"
                        class="transition-filter duration-150 rounded-sm group-hover/cover:brightness-25"
                    />
                    <PlayIcon :class="cn(
                        'transition-opacity duration-150 fill-foreground stroke-foreground opacity-0 group-hover/cover:opacity-100',
                        'absolute top-[50%] left-[50%] translate-x-[-50%] translate-y-[-50%]'
                    )"/>
                </div>
                <div class="w-full">
                    <p class="font-medium text-foreground truncate">{{ item.value.title }}</p>
                    <p class="w-fit text-sm text-muted-foreground truncate hover:underline">
                        {{ item.type === 'playlist' ? item.value.owner.username : item.value.author.username }}
                    </p>
                </div>
                <Badge variant="secondary">
                    {{ item.type === 'playlist' ? 'Плейлист' : 'Композиция' }}
                </Badge>
                <Button
                    variant="ghost"
                    size="icon-sm"
                    class="rounded-full"
                    @click.prevent="() => {}"
                >
                    <EllipsisIcon/>
                </Button>
                <Button
                    variant="ghost"
                    size="icon-sm"
                    class="rounded-full"
                    disabled
                >
                    <CirclePlusIcon/>
                </Button>
            </RouterLink>
        </AnimateGroup>
    </PageView>
</template>