<script setup lang="ts">
import {DropdownMenu, DropdownMenuTrigger, DropdownMenuContent} from "@/components/ui/dropdown-menu";
import {Music2Icon, MusicIcon} from '@lucide/vue';
</script>

<template>
    <DropdownMenu>
        <DropdownMenuTrigger>
            <slot/>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="start" class="border-none backdrop-blur-2xl bg-muted/50">
            <div class="flex gap-2 p-2 items-center rounded-sm hover:bg-muted/40">
                <div class="size-14 p-4 bg-muted rounded-full">
                    <MusicIcon class="size-6"/>
                </div>
                <div>
                    <p class="text-base font-bold">Композиция</p>
                    <p class="text-sm text-muted-foreground">Загрузить и опубликовать новую композицию.</p>
                </div>
            </div>
            <RouterLink :to="{ name: 'LoadTrack' }">
                <div class="flex gap-2 p-2 items-center rounded-sm hover:bg-muted/40">
                    <div class="size-14 p-4 bg-muted rounded-full">
                        <Music2Icon class="size-6"/>
                    </div>
                    <div>
                        <p class="text-base font-bold">Композиция</p>
                        <p class="text-sm text-muted-foreground">Загрузить и опубликовать новую композицию.</p>
                    </div>
                </div>
            </RouterLink>
        </DropdownMenuContent>
    </DropdownMenu>
</template>
