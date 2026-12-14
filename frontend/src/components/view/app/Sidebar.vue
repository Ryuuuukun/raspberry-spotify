<script setup lang="ts">
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuSeparator
} from "@/components/ui/dropdown-menu";
import {PlusIcon, SearchIcon, LibraryIcon, UserRoundIcon, CircleUserRoundIcon, SettingsIcon, LogOutIcon} from "@lucide/vue";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import LibraryCreateContext from "@/components/view/app/library/LibraryCreateContext.vue";
import PlaylistCoverCard from "@/components/view/app/playlist/PlaylistCoverCard.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import {useLibraryStore} from "@/stores/library.ts";
import {useAuthStore} from "@/stores/auth.ts";
import {onMounted} from "vue";
import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";

const library = useLibraryStore();
const auth = useAuthStore();

onMounted(() => {
    library.load();
});
</script>

<template>
    <div class="flex h-full min-h-0 w-20 shrink-0 flex-col rounded-lg bg-background">
        <div class="flex flex-col shrink-0 p-3 gap-2 items-center">
            <DropdownMenu>
                <DropdownMenuTrigger>
                    <Avatar
                        src="https://i.pinimg.com/736x/45/37/58/4537588f7eeece9f96e083da85b98d1f.jpg"
                        img-class="size-10"
                        content-class="bg-muted text-primary font-medium"
                    >
                        <template #tooltip>{{ auth.user?.name }}</template>
                    </Avatar>
                </DropdownMenuTrigger>
                <DropdownMenuContent side="right" align="start" class="w-50">
                    <DropdownMenuItem>
                        <UserRoundIcon/> Аккаунт
                    </DropdownMenuItem>
                    <DropdownMenuItem>
                        <CircleUserRoundIcon/> Профиль
                    </DropdownMenuItem>
                    <DropdownMenuItem>
                        <SettingsIcon/> Настройки
                    </DropdownMenuItem>
                    <DropdownMenuSeparator/>
                    <DropdownMenuItem variant="destructive" @click="auth.logout">
                        <LogOutIcon/> Выйти
                    </DropdownMenuItem>
                </DropdownMenuContent>
            </DropdownMenu>
            <Button variant="ghost" size="icon-lg" class="rounded-full">
                <SearchIcon/>
            </Button>
            <LibraryCreateContext>
                <Button variant="ghost" size="icon-lg" class="rounded-full">
                    <PlusIcon/>
                </Button>
            </LibraryCreateContext>
            <Button variant="ghost" size="icon-lg" class="rounded-full">
                <LibraryIcon/>
            </Button>
        </div>
        <ScrollArea class="min-h-0 w-full flex-1 px-2" @update="library.more">
            <div class="flex flex-col pb-2">
                <template v-for="item in library.items">
                    <RouterLink :to="{ name: 'Playlist', params: { id: item.id } }">
                        <LibraryPlaylistContext :item="item">
                            <PlaylistCoverCard :item="item"/>
                        </LibraryPlaylistContext>
                    </RouterLink>
                </template>
            </div>
        </ScrollArea>
    </div>
</template>
