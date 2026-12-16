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

import PlaylistCoverCard from "@/components/view/app/playlist/PlaylistCoverCard.vue";
import CreateContext from "@/components/view/app/context/CreateContext.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import {useLibraryStore} from "@/stores/library.ts";
import {useAuthStore} from "@/stores/auth.ts";
import {onMounted} from "vue";
import LibraryPlaylistContext from "@/components/view/app/library/LibraryPlaylistContext.vue";
import {useRoute} from "vue-router";
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";

const library = useLibraryStore();
const auth = useAuthStore();

const route = useRoute();

onMounted(() => {
    library.load();
    library.startSync();
});
</script>

<template>
    <div class="flex h-full min-h-0 w-20 shrink-0 flex-col rounded-lg bg-background">
        <div class="flex flex-col shrink-0 p-3 gap-2 items-center">
            <DropdownMenu>
                <DropdownMenuTrigger>
                    <Avatar
                        class="size-12"
                    />
                </DropdownMenuTrigger>
                <DropdownMenuContent side="right" align="start" class="border-none w-50">
                    <DropdownMenuItem>
                        <UserRoundIcon/> Аккаунт
                    </DropdownMenuItem>
                    <RouterLink :to="{ name: 'Profile', params: { id: '0' } }">
                        <DropdownMenuItem>
                            <CircleUserRoundIcon/> Профиль
                        </DropdownMenuItem>
                    </RouterLink>
                    <DropdownMenuItem>
                        <SettingsIcon/> Настройки
                    </DropdownMenuItem>
                    <DropdownMenuSeparator/>
                    <DropdownMenuItem variant="destructive" @click="auth.logout">
                        <LogOutIcon/> Выйти
                    </DropdownMenuItem>
                </DropdownMenuContent>
            </DropdownMenu>
            <RouterLink :to="{ name: 'Search' }" custom v-slot="{ navigate }">
                <Tooltip>
                    <TooltipTrigger>
                        <Button
                            :variant="route.name === 'Search' ? 'default' : 'ghost'"
                            size="icon"
                            class="rounded-full"
                            @click="navigate"
                        >
                            <SearchIcon/>
                        </Button>
                        <TooltipContent side="right" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                            Поиск
                        </TooltipContent>
                    </TooltipTrigger>
                </Tooltip>
            </RouterLink>
            <DropdownMenu>
                <DropdownMenuTrigger>
                    <Tooltip>
                        <TooltipTrigger>
                            <Button variant="ghost" size="icon" class="rounded-full">
                                <PlusIcon/>
                            </Button>
                        </TooltipTrigger>
                        <TooltipContent side="right" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                            Новый плейлист/композиция
                        </TooltipContent>
                    </Tooltip>
                </DropdownMenuTrigger>
                <DropdownMenuContent side="right" align="start" class="w-100 border-none">
                    <CreateContext/>
                </DropdownMenuContent>
            </DropdownMenu>
            <RouterLink :to="{ name: 'Library' }" custom v-slot="{ navigate }">
                <Tooltip>
                    <TooltipTrigger>
                        <Button
                            :variant="route.name === 'Library' ? 'default' : 'ghost'"
                            size="icon"
                            class="rounded-full"
                            @click="navigate"
                        >
                            <LibraryIcon/>
                        </Button>
                    </TooltipTrigger>
                    <TooltipContent side="right" class="text-foreground bg-muted-foreground/30 backdrop-blur-2xl shadow-2xl">
                        Моя медиатека
                    </TooltipContent>
                </Tooltip>
            </RouterLink>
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
