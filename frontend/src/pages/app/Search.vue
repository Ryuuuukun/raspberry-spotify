<script setup lang="ts">
import {SearchIcon, XIcon, CirclePlusIcon, EllipsisIcon} from '@lucide/vue';
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";

import Cover from "@/components/view/app/Cover.vue";

import {usePageable} from "@/composable/usePageable.ts";
import {search} from "@/api/axios.ts";

import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import {cn} from "cn";

import type {Playlist} from "@/types/playlists.ts";
import type {Track} from "@/types/track.ts";
import {Badge} from "@/components/ui/badge";

type SearchItem = { type: 'track', value: Track } | { type: 'playlist', value: Playlist };

const query = ref('');
const type  = ref<'ALL' | 'TRACKS' | 'PLAYLISTS'>('ALL');
const scope = ref<'OWN' | 'ALL'>('ALL');

watch(scope, () => finds.refresh());
watch(query, () => finds.refresh());

const searching = ref(false);
const searchRef = useTemplateRef('searchRef');

const preview = computed(() => query.value.length > 10 ? query.value.slice(0, 10) + '...' : query.value);

const finds = usePageable<SearchItem>(async pageable => {
    const response = (await search.get('/api/search', {
        params: {
            q: query.value,
            type: 'ALL',
            scope: scope.value,

            page: pageable.page,
            size: pageable.size,
            sort: 'createdAt,desc'
        }
    })).data;

    const { content: TracksContent, page: TracksPage } = response.tracks;
    const { content: PlaylistsContent, page: PlaylistsPage } = response.playlists;

    return {
        content: [
            ...TracksContent.map((e: Track) => ({ type: 'track', value: e as Track })),
            ...PlaylistsContent.map((e: Playlist) => ({ type: 'playlist', value: e as Playlist }))
        ],
        page: {
            size:          pageable.size,
            number:        TracksPage.number,
            totalElements: TracksPage.totalElements + PlaylistsPage.totalElements,
            totalPages:    Math.max(TracksPage.totalPages, PlaylistsPage.totalPages)
        }
    };
});

const items = ref<SearchItem[]>([]);

watch([type, () => finds.items.value], () => {
    if (type.value === 'ALL') {
        items.value = [...finds.items.value];
    } else if (type.value === 'TRACKS') {
        items.value = finds.items.value.filter(e => e.type === 'track');
    } else {
        items.value = finds.items.value.filter(e => e.type === 'playlist');
    }
}, { deep: true, immediate: true });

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
    <PageView  @more="finds.more">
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
        <TransitionGroup
            tag="div"
            name="track"
            appear
            class="relative p-5"
            move-class="transition-transform duration-300 ease-[cubic-bezier(0.22,1,0.36,1)]"
            enter-active-class="transition-[opacity,transform] duration-300 ease-[cubic-bezier(0.22,1,0.36,1)]"
            enter-from-class="opacity-0 translate-y-2 scale-[0.98]"
            enter-to-class="opacity-100 translate-y-0 scale-100"
            leave-active-class="absolute left-5 right-5 transition-all duration-300 ease-in pointer-events-none"
            leave-from-class="opacity-100 translate-y-0 scale-100"
            leave-to-class="opacity-0 blur-sm -translate-y-1 scale-[0.98]"
        >
            <RouterLink
                v-for="item in items"
                :key="item.value.id"
                :to="{ name: (item.type === 'track' ? 'Track' : 'Playlist'), params: { id: item.value.id } }"
                :class="cn(
                    'group w-full flex p-1 pr-3 gap-2 items-center',
                    'rounded-lg hover:bg-muted/50'
                )"
            >
                <Cover :src="item.value.coverArt" class="shrink-0 size-14 rounded-sm"/>
                <div class="w-full">
                    <p class="font-medium text-foreground truncate">{{ item.value.title }}</p>
                    <p class="w-fit text-sm text-muted-foreground truncate hover:underline">
                        {{ (item.type === 'playlist' ? item.value.owner.username : item.value.author.username) }}
                    </p>
                </div>
                <Badge variant="secondary">
                    {{ item.type === 'playlist' ? 'Плейлист' : 'Композиция' }}
                </Badge>
                <Button
                    variant="ghost"
                    size="icon-sm"
                    class="rounded-full"
                    disabled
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
        </TransitionGroup>
    </PageView>
</template>