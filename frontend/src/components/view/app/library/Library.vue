<script setup lang="ts">
import {Grid2X2Icon, ListIcon, TextAlignJustifyIcon, XIcon, SearchIcon, ExpandIcon, LibraryIcon, PlusIcon} from "@lucide/vue";
import {InputGroup, InputGroupAddon, InputGroupButton, InputGroupInput} from "@/components/ui/input-group";
import {useLibraryStore} from "@/stores/library.ts";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import PlaylistCoverCard from "@/components/view/app/playlist/PlaylistCoverCard.vue";
import PlaylistShortCard from "@/components/view/app/playlist/PlaylistShortCard.vue";
import PlaylistSplashCard from "@/components/view/app/playlist/PlaylistSplashCard.vue";
import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";
import LibraryCreateContext from "@/components/view/app/library/LibraryCreateContext.vue";
import LibrarySelectContext from "@/components/view/app/library/LibrarySelectContext.vue";

import {computed, onMounted, onUnmounted, ref, watch} from "vue";

const props = defineProps({
    collapsed: {
        type: Boolean,
        default: false
    }
});

const emits = defineEmits([
    'expand'
]);

// view model & sort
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

const library = useLibraryStore();

const searching = ref(false);
const search = ref('');
const searchview = computed(() => search.value.slice(0, 10) + (search.value.length > 10 ? '...' : ''));

const searchRef = ref<InstanceType<typeof InputGroupInput> | null>(null);

watch(() => model.value.sort, async () => {
    await library.changeSort(model.value.sort.value, model.value.order);
});

watch(() => model.value.order, async () => {
    await library.changeSort(model.value.sort.value, model.value.order);
});

onMounted(async () => {
    await library.changeSort(model.value.sort.value, model.value.order);
    await library.startSync();
});

onUnmounted(() => {
    library.stopSync();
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
    <div class="w-full h-full flex flex-col">
        <div v-if="collapsed" class="w-full py-4 flex flex-col gap-2 items-center">
            <Button variant="ghost" size="icon" class="rounded-full">
                <LibraryIcon class="size-5"/>
            </Button>
            <LibraryCreateContext>
                <Button variant="ghost" size="icon" class="rounded-full">
                    <PlusIcon class="size-5"/>
                </Button>
            </LibraryCreateContext>
        </div>
        <div v-else class="w-full space-y-2 px-4 py-4">
            <div class="flex gap-2 items-center">
                <Button variant="ghost" size="icon-lg" class="rounded-full">
                    <LibraryIcon class="size-5"/>
                </Button>
                <p class="w-full font-medium">Моя медиатека</p>
                <Button variant="ghost" size="icon" class="rounded-full">
                    <ExpandIcon/>
                </Button>
            </div>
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
                <div v-if="!searching" class="flex gap-2">
                    <Button
                        :variant="searchview ? 'default' : 'secondary'"
                        :size="searchview ? 'default' : 'icon'"
                        class="rounded-full"
                        @click="searching = true"
                    >
                        <SearchIcon/>
                        <p v-if="searchview">{{ searchview }}</p>
                    </Button>
                    <Button
                        v-if="searchview"
                        size="icon"
                        class="rounded-full"
                        @click="search = ''"
                    >
                        <XIcon/>
                    </Button>
                    <LibraryCreateContext>
                        <Button variant="secondary" class="rounded-full">
                            <PlusIcon/>
                            <p>Создать</p>
                        </Button>
                    </LibraryCreateContext>
                    <LibrarySelectContext
                        :model-value="model"
                        :options="ViewOptions"
                    />
                </div>
                <div v-else
                     @keydown.esc="onDisableSearch($event); search = '';"
                     @keydown.enter="onDisableSearch"
                     @focusout="onDisableSearch"
                >
                    <InputGroup class="rounded-full">
                        <InputGroupAddon>
                            <SearchIcon/>
                        </InputGroupAddon>
                        <InputGroupInput
                            v-model="search"
                            ref="searchRef"
                        />
                        <InputGroupButton
                            v-if="search"
                            variant="link"
                            class="rounded-full"
                            :size="null"
                            @click="search = ''"
                        >
                            <XIcon/>
                        </InputGroupButton>
                    </InputGroup>
                </div>
            </Transition>
        </div>
        <ScrollArea class="flex-1 px-2" @update="library.more">
            <div :class="{
                'grid grid-cols-[repeat(auto-fit,minmax(120px,1fr))]': !collapsed && model.view.type === 'grid'
            }">
                <LibraryPlaylistContext
                    v-for="item in library.items"
                    :item="item"
                >
                    <RouterLink :to="{ name: 'Playlist', params: { id: item.id } }">
                        <PlaylistCoverCard
                            v-if="collapsed || model.view.type === 'grid'"
                            :item="item"
                        />
                        <PlaylistShortCard
                            v-else-if="!collapsed && model.view.type === 'short'"
                            :item="item"
                        />
                        <PlaylistSplashCard
                            v-else-if="!collapsed && model.view.type === 'list'"
                            :item="item"
                        />
                    </RouterLink>
                </LibraryPlaylistContext>
                <div class="size-2"></div>
            </div>
        </ScrollArea>
    </div>
</template>