<script setup lang="ts">
import {SearchIcon, PlusIcon, XIcon, TextAlignJustifyIcon, ListIcon, Grid2X2Icon} from '@lucide/vue';
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";

import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";
import PlaylistCoverCard from "@/components/view/app/playlist/PlaylistCoverCard.vue";
import PlaylistSplashCard from "@/components/view/app/playlist/PlaylistSplashCard.vue";
import LibrarySelectContext from "@/components/view/app/library/LibrarySelectContext.vue";
import PlaylistShortCard from "@/components/view/app/playlist/PlaylistShortCard.vue";

import {onMounted, ref, useTemplateRef, watch} from "vue";
import {useLibraryStore} from "@/stores/library.ts";

const library = useLibraryStore();

const ViewOptions = {
    sorts: [
        { label: 'Недавние', value: 'createdAt' },
        { label: 'По алфавиту', value: 'title' },
    ],
    views: [
        { type: 'short', icon: TextAlignJustifyIcon },
        { type: 'list',  icon: ListIcon             },
        { type: 'grid',  icon: Grid2X2Icon          }
    ]
};

const model = ref({
    order: 'asc',
    sort: ViewOptions.sorts[0],
    view: ViewOptions.views[1]
});
watch(() => model.value.sort, async () => {
    await library.changeSort(`${model.value.sort.value},${model.value.order}`);
});

watch(() => model.value.order, async () => {
    await library.changeSort(`${model.value.sort.value},${model.value.order}`);
});


const searching = ref(false);
const search = ref('');

const searchRef = useTemplateRef('searchRef');

onMounted(() => {
    library.more();
    library.startSync();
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
    <PageView>
        <template #header>
            <p class="text-xl font-bold">Моя медиатека</p>
        </template>
        <div class="p-5">
            <p class="font-bold text-2xl">Моя медиатека</p>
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
                     @keydown.esc="onDisableSearch($event); search = '';"
                     @keydown.enter="onDisableSearch"
                     @focusout="onDisableSearch"
                >
                    <InputGroup class="rounded-full w-100">
                        <InputGroupAddon>
                            <SearchIcon/>
                        </InputGroupAddon>
                        <InputGroupInput ref="searchRef" placeholder="Поиск"/>
                    </InputGroup>
                    <Button variant="secondary" size="icon" class="rounded-full" @click="searching = false">
                        <XIcon/>
                    </Button>
                </div>
                <div v-else class="w-fit flex gap-2">
                    <Button
                        size="icon"
                        variant="secondary"
                        class="rounded-full"
                        @click="searching = true"
                    >
                        <SearchIcon/>
                    </Button>
                    <Button
                        variant="secondary"
                        class="rounded-full"
                    >
                        <PlusIcon/> Добавить
                    </Button>
                    <LibrarySelectContext :options="ViewOptions" v-model="model"/>
                </div>
            </Transition>
        </div>
        <div class="p-5"
             :class="model.view.type === 'grid'
              ? 'grid grid-cols-[repeat(auto-fill,minmax(180px,1fr))] gap-1'
              : 'flex flex-col'"
        >
            <LibraryPlaylistContext
                v-for="item in library.items"
                :item="item"
            >
                <RouterLink :to="{ name: 'Playlist', params: { id: item.id } }" >
                    <PlaylistCoverCard  v-if="model.view.type === 'grid'"  :item="item"/>
                    <PlaylistSplashCard v-if="model.view.type === 'list'"  :item="item"/>
                    <PlaylistShortCard  v-if="model.view.type === 'short'" :item="item"/>
                </RouterLink>
            </LibraryPlaylistContext>
        </div>
    </PageView>
</template>