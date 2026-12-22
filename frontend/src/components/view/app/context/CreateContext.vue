<script setup lang="ts">
import {CircleDotIcon, EighthNoteIcon} from "@lucide/vue";

import {usePlaylist} from "@/api/services/playlist.ts";
import {useRouter} from "vue-router";
import {cn} from "cn";

const service = usePlaylist();
const router = useRouter();

async function onCreatePlaylist() {
    const id = (await service.create({
        title:      'Новый плейлист',
        visibility: 'private'
    })).id;
    router.push({ name: 'Playlist', params: { id } });
}
</script>

<template>
    <div>
        <div :class="cn(
                'group flex items-center gap-2 p-2 cursor-pointer',
                'rounded-sm transition-all duration-200 hover:bg-muted/50'
            )"
            @click.prevent="onCreatePlaylist"
        >
            <div :class="cn(
                'size-14 flex items-center justify-center',
                'bg-muted rounded-full transition-all duration-200',
                'group-hover:bg-primary/10'
            )">
                <CircleDotIcon :class="cn(
                    'size-[40%] stroke-foreground/50',
                    'transition-all duration-200',
                    'group-hover:stroke-primary'
                )"/>
            </div>
            <div>
                <p class="text-md font-bold text-foreground">Новый плейлист</p>
                <p class="text-sm text-muted-foreground">Создайте плейлист с треками</p>
            </div>
        </div>
        <RouterLink :to="{ name: 'Upload' }">
            <div :class="cn(
                'group flex items-center gap-2 p-2 cursor-pointer',
                'rounded-sm transition-all duration-200 hover:bg-muted/50'
            )">
                <div :class="cn(
                    'size-14 flex items-center justify-center',
                    'bg-muted rounded-full transition-all duration-200',
                    'group-hover:bg-primary/10'
                )">
                    <EighthNoteIcon :class="cn(
                        'size-[40%] stroke-foreground/50',
                        'transition-all duration-200',
                        'group-hover:stroke-primary'
                    )"/>
                </div>
                <div>
                    <p class="text-md font-bold text-foreground">Новая композиция</p>
                    <p class="text-sm text-muted-foreground">Загрузите новую композицию</p>
                </div>
            </div>
        </RouterLink>
    </div>
</template>