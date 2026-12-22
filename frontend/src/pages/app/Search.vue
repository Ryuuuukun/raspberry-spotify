<script setup lang="ts">
import {SearchIcon, XIcon} from '@lucide/vue';
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";

import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";

import type {Playlist} from "@/types/playlist.ts";
import type {Track} from "@/types/track.ts";
import type {Page} from "@/types/page.ts";
import type {User} from "@/types/user.ts";

type SearchItem = { type: 'track', value: Track } | { type: 'playlist', value: Playlist } | { type: 'user', value: User };

import {usePageable} from "@/composable/usePageable.ts";
import {search} from "@/api/axios.ts";

import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import SearchListCard from "@/components/view/app/cards/search/SearchListCard.vue";

const query = ref('');
const type  = ref<'ALL' | 'TRACKS' | 'PLAYLISTS' | 'USERS'>('ALL');
const scope = ref<'OWN' | 'ALL'>('ALL');

watch(() => query.value, async () => await finds.refresh());
watch(() => scope.value, async () => await finds.refresh());

const searching = ref(false);
const searchRef = useTemplateRef('searchRef');

const preview = computed(() => query.value.length > 10 ? query.value.slice(0, 10) + '...' : query.value);

const finds = usePageable<SearchItem>(
    async p => {
        const data = (await search.get('/api/search', {
            params: {
                q: query.value,
                type: 'ALL',
                scope: scope.value,

                page: p.page,
                size: p.size,
                sort: p.sort
            }
        })).data;

        console.log(data);

        const pagePlaylists = data.playlists;
        const pageTracks = data.tracks;
        const pageUsers = data.users;

        const playlists = pagePlaylists.content;
        const tracks = pageTracks.content;
        const users = pageUsers.content;

        const result: SearchItem[] = [
            ...playlists.map((e: Playlist) => ({ type: 'playlist', value: e })),
            ...tracks.map((e: Track) => ({ type: 'track', value: e })),
            ...users.map((e: User) => ({ type: 'user', value: e }))
        ];

        result.sort((a, b) => new Date(b.value.updatedAt).getTime() - new Date(a.value.updatedAt).getTime());

        return {
            content: result,
            page: {
                size:          pagePlaylists.page.size + pagePlaylists.page.size + pageUsers.page.size,
                number:        pageTracks.page.number,
                totalElements: pageTracks.page.totalElements + pagePlaylists.page.totalElements + pageUsers.page.totalElements,
                totalPages:    Math.max(pageTracks.page.totalPages, pagePlaylists.page.totalPages, pageUsers.page.totalPages)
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
                type.value === 'PLAYLISTS' && e.type === 'playlist' ||
                type.value === 'TRACKS' && e.type === 'track' ||
                type.value === 'USERS' && e.type === 'user');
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
                    <Button
                        :variant="type === 'USERS' ? 'default' : 'secondary'"
                        class="rounded-full"
                        @click="type = 'USERS'"
                    >
                        Исполнители
                    </Button>
                </div>
            </Transition>
        </div>
        <AnimateGroup class="relative w-full min-w-0 p-3">
            <SearchListCard
                v-for="item in items"
                :key="item.value.id"
                :item="item"
            />
        </AnimateGroup>
    </PageView>
</template>