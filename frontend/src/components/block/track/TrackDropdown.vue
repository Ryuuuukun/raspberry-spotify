<script setup>
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuPortal,
    DropdownMenuGroup,
    DropdownMenuItem,
    DropdownMenuSub,
    DropdownMenuSubContent,
    DropdownMenuSubTrigger, DropdownMenuSeparator
} from "@/components/ui/dropdown-menu/index.ts";
import ScrollArea from "@/components/ui/scroll-area/ScrollArea.vue";
import {InputGroup, InputGroupAddon, InputGroupInput} from "@/components/ui/input-group/index.ts";
import {PlusIcon, LinkIcon, HeartIcon, SearchIcon} from '@lucide/vue';

import {onMounted, ref} from "vue";
import backendClient from "@/api/axios.js";

const playlists = ref([]);
const page = ref(0);
const total = ref(0);

const props = defineProps({
    disabled: {
        type: Boolean,
        default: false
    },
});

onMounted(async () => {
    await onLoadMore();
});

async function onLoadPlaylists(page, size) {
    const { data } = await backendClient.get('/api/playlists/owner', {
        params: {
            page,
            size
        }
    });

    total.value = data.page.totalPages;
    return data.content;
}

async function onLoadMore() {
    if (page.value + 1 <= total.value || total.value === 0) {
        playlists.value.push(...(await onLoadPlaylists(page.value++, 10)));
    }
}

</script>

<template>
    <DropdownMenu>
        <DropdownMenuTrigger :disabled="props.disabled">
            <slot/>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end" class="border-none">
            <DropdownMenuGroup>
                <DropdownMenuSub>
                    <DropdownMenuSubTrigger>
                        <PlusIcon/> Добавить в плейлист
                    </DropdownMenuSubTrigger>
                    <DropdownMenuPortal>
                        <DropdownMenuSubContent class="flex flex-col w-60 h-60 border-none">
                            <ScrollArea class="h-full" @update="onLoadMore">
                                <InputGroup class="sticky top-0 border-none bg-muted z-1">
                                    <InputGroupAddon>
                                        <SearchIcon/>
                                    </InputGroupAddon>
                                    <InputGroupInput placeholder="Поиск плейлиста" class="outline-none"/>
                                </InputGroup>
                                <DropdownMenuItem v-for="item in playlists" :key="item.id">
                                    {{ item.title }}
                                </DropdownMenuItem>
                            </ScrollArea>
                        </DropdownMenuSubContent>
                    </DropdownMenuPortal>
                </DropdownMenuSub>
                <DropdownMenuItem>
                    <HeartIcon/> Добавить в плейлист «Любимые треки»
                </DropdownMenuItem>
            </DropdownMenuGroup>
            <DropdownMenuSeparator/>
            <DropdownMenuItem>
                <LinkIcon/> Поделиться
            </DropdownMenuItem>
        </DropdownMenuContent>
    </DropdownMenu>
</template>