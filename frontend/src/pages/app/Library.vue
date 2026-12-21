<script setup lang="ts">
import {SearchIcon, PlusIcon, XIcon, TextAlignJustifyIcon, ListIcon, Grid2X2Icon} from '@lucide/vue';
import {DropdownMenu, DropdownMenuTrigger, DropdownMenuContent} from "@/components/ui/dropdown-menu";
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group";
import {PageView} from "@/components/ui/page-view";
import {Button} from "@/components/ui/button";

import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";
import LibrarySelectContext from "@/components/view/app/library/LibrarySelectContext.vue";
import CreateContext from "@/components/view/app/context/CreateContext.vue";
import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";
import CoverCard from "@/components/view/app/cards/CoverCard.vue";
import ShortCard from "@/components/view/app/cards/ShortCard.vue";
import ListCard from "@/components/view/app/cards/ListCard.vue";

import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import {useLibrary} from "@/composable/useLibrary.ts";

const library = useLibrary();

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
    await library.sort(`${model.value.sort.value},${model.value.order}`);
});

watch(() => model.value.order, async () => {
    await library.sort(`${model.value.sort.value},${model.value.order}`);
});

const searching = ref(false);
const preview = computed(() => {
    const query = library.query.value;

    return query && query.length > 10 ? query.slice(0, 10) + '...' : query;
});

const searchRef = useTemplateRef('searchRef');

onMounted(() => {
    onLoad();
});

async function onLoad() {
    await library.sort(`${model.value.sort.value},${model.value.order}`);
    library.startSync();
}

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
    <PageView @more="library.more">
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
                     @keydown.esc="onDisableSearch($event); library.query.value = '';"
                     @keydown.enter="onDisableSearch"
                     @focusout="onDisableSearch"
                >
                    <InputGroup class="rounded-full w-100">
                        <InputGroupAddon>
                            <SearchIcon/>
                        </InputGroupAddon>
                        <InputGroupInput
                            v-model="library.query.value"
                            ref="searchRef"
                            placeholder="Поиск"
                        />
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
                    <Button v-if="preview" size="icon" class="rounded-full" @click="library.query.value = ''">
                        <XIcon/>
                    </Button>
                    <DropdownMenu>
                        <DropdownMenuTrigger>
                            <Button
                                variant="secondary"
                                class="rounded-full"
                            >
                                <PlusIcon/> Добавить
                            </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent side="bottom" align="start" class="w-100 border-none">
                            <CreateContext/>
                        </DropdownMenuContent>
                    </DropdownMenu>
                    <LibrarySelectContext :options="ViewOptions" v-model="model"/>
                </div>
            </Transition>
        </div>
        <AnimateGroup class="relative p-5" :class="model.view.type === 'grid' ? 'grid grid-cols-[repeat(auto-fill,minmax(180px,1fr))] gap-1' : 'flex flex-col'">
            <div
                v-for="item in library.items.value"
                :key="item.id"
                class="min-w-0 w-full"
            >
                <LibraryPlaylistContext :item="item">
                    <RouterLink :to="{ name: 'Playlist', params: { id: item.id } }" custom v-slot="{ navigate }">
                        <CoverCard v-if="model.view.type === 'grid'"
                                   type="playlist"
                                   :playlist="item"
                                   show-playing
                                   @click="navigate()"
                        />
                        <ListCard v-else-if="model.view.type === 'list'"
                                  type="playlist"
                                  :playlist="item"
                                  show-playing
                                  @click="navigate()"
                        />
                        <ShortCard v-else-if="model.view.type === 'short'"
                                   class="w-full"
                                   type="playlist"
                                   :playlist="item"
                                   show-playing
                                   @click="navigate()"
                        />
                    </RouterLink>
                </LibraryPlaylistContext>
            </div>
        </AnimateGroup>
    </PageView>
</template>