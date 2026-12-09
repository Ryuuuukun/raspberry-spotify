<script setup lang="ts">
import {Grid2X2Icon, ListIcon, TextAlignJustifyIcon, LibraryIcon, PlusIcon} from "@lucide/vue";
import {useLibraryStore} from "@/stores/library.ts";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import PlaylistCoverCard from "@/components/view/app/playlist/PlaylistCoverCard.vue";
import PlaylistShortCard from "@/components/view/app/playlist/PlaylistShortCard.vue";
import PlaylistSplashCard from "@/components/view/app/playlist/PlaylistSplashCard.vue";
import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";
import LibraryCreateContext from "@/components/view/app/library/LibraryCreateContext.vue";

import {onMounted, onUnmounted, ref} from "vue";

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

onMounted(async () => {
    await library.load();
    await library.startSync();
});

onUnmounted(() => {
    library.stopSync();
});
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
            </div>
        </div>
        <ScrollArea class="flex-1 px-2" @update="library.more">
            <div :class="{
                'grid grid-cols-[repeat(auto-fit,minmax(120px,1fr))]': !collapsed && model.view.type === 'grid'
            }">
                <div class="size-2"></div>
                <LibraryPlaylistContext
                    v-for="item in library.items"
                    :item="item"
                >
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
                </LibraryPlaylistContext>
                <div class="size-2"></div>
            </div>
        </ScrollArea>
    </div>
</template>