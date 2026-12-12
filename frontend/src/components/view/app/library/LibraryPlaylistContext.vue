<script setup lang="ts">
import {ContextMenu, ContextMenuContent, ContextMenuItem, ContextMenuTrigger} from '@/components/ui/context-menu';
import {GitPullRequestCreateArrowIcon, LockIcon,  PenIcon, ShareIcon, TrashIcon} from '@lucide/vue';

import {type Playlist} from '@/types/playlists.ts';

const props = defineProps<{
    item: Playlist;
}>();
</script>

<template>
    <ContextMenu>
        <ContextMenuTrigger>
            <slot/>
        </ContextMenuTrigger>
        <ContextMenuContent>
            <ContextMenuItem>
                <GitPullRequestCreateArrowIcon/>
                <p>Добавить в очередь</p>
            </ContextMenuItem>
            <ContextMenuItem>
                <ShareIcon/>
                <p>Поделиться</p>
            </ContextMenuItem>
            <ContextMenuItem>
                <LockIcon/>
                <p>Закрыть доступ</p>
            </ContextMenuItem>
            <ContextMenuItem>
                <PenIcon/>
                <p>Изменить сведения</p>
            </ContextMenuItem>
            <ContextMenuItem variant="destructive">
                <TrashIcon/>
                <p>Удалить</p>
            </ContextMenuItem>
        </ContextMenuContent>
    </ContextMenu>
</template>