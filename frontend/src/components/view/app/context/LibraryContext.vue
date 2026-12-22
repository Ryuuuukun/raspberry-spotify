<script setup lang="ts">
import {PinIcon, TrashIcon, PenIcon} from '@lucide/vue';
import {
    ContextMenu,
    ContextMenuTrigger,
    ContextMenuItem,
    ContextMenuContent,
    ContextMenuSeparator
} from "@/components/ui/context-menu";

import type {LibraryItem} from "@/types/library.ts";
import type {User} from "@/types/user.ts";

import {useUser} from "@/api/services/users.ts";
import {client} from "@/api/axios.ts";

import {computed, onMounted, ref} from "vue";
import {cn} from "cn";
import {usePlaylist} from "@/api/services/playlist.ts";

const playlistService = usePlaylist();

const user = ref<User | null>(null);

const props = defineProps<{
    item: LibraryItem,
}>();

const my = computed(() =>
    Boolean(props.item.type === 'PLAYLIST' && user.value && props.item.object.owner.id === user.value.id));

onMounted(async () => {
    user.value = await useUser().getMe();
});

async function onPinItem() {
    await client.post(`/api/library/pined/${props.item.id}`, null, {
        params: { value: !props.item.pined }
    });
}

async function onTrashItem() {
    await client.delete(`/api/library/${props.item.id}`);
}

async function onDeletePlaylist() {
    await playlistService.remove(props.item.object.id);
}
</script>

<template>
    <ContextMenu>
        <ContextMenuTrigger>
            <slot/>
        </ContextMenuTrigger>
        <ContextMenuContent class="w-60">
            <ContextMenuItem @click="onPinItem">
                <PinIcon :class="cn( item.pined && 'stroke-primary fill-primary' )"/>
                {{ item.pined ? 'Открепить' : 'Закрепить' }}
            </ContextMenuItem>
            <ContextMenuItem v-if="my">
                <PenIcon/>
                Изменить сведения
            </ContextMenuItem>
            <ContextMenuSeparator/>
            <ContextMenuItem
                variant="destructive"
                class="text-destructive focus:text-destructive"
                @click="my ? onDeletePlaylist() : onTrashItem()"
            >
                <TrashIcon class="stroke-destructive"/>
                {{ my ? 'Удалить плейлист' : 'Убрать из библиотеки' }}
            </ContextMenuItem>
        </ContextMenuContent>
    </ContextMenu>
</template>