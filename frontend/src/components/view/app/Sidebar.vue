<script setup lang="ts">
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuSeparator
} from "@/components/ui/dropdown-menu";
import {PlusIcon, SearchIcon, LibraryIcon, UserRoundIcon, CircleUserRoundIcon, SettingsIcon, LogOutIcon} from "@lucide/vue";
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import type {User} from "@/types/user.ts";

import ArtistCoverCard from "@/components/view/app/cards/ArtistCoverCard.vue";
import LibraryContext from "@/components/view/app/context/LibraryContext.vue";
import CreateContext from "@/components/view/app/context/CreateContext.vue";
import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";
import CoverCard from "@/components/view/app/cards/CoverCard.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import {useAuthStore} from "@/stores/auth.ts";
import {onMounted, onUnmounted, ref} from "vue";
import {useRoute} from "vue-router";
import {useLibrary} from "@/composable/useLibrary.ts";
import {cn} from "cn";
import {useUser} from "@/api/services/users.ts";

const userService = useUser();
const auth = useAuthStore();
const route = useRoute();
const library = useLibrary();

const user = ref<User | null>(null);
const inset = ref(false);

onMounted(async () => {
    await library.more();
    library.startSync();

    user.value = await userService.getMe();
});

onUnmounted(() => {
    library.stopSync();
});
</script>

<template>
    <div class="flex h-full min-h-0 w-20 shrink-0 flex-col rounded-lg bg-background">
        <div class="flex flex-col shrink-0 p-3 gap-2 items-center">
            <DropdownMenu>
                <DropdownMenuTrigger>
                    <Avatar
                        :src="user?.avatarUrl"
                        class="size-12"
                    />
                </DropdownMenuTrigger>
                <DropdownMenuContent side="right" align="start" class="border-none w-50">
                    <DropdownMenuItem>
                        <UserRoundIcon/> Аккаунт
                    </DropdownMenuItem>
                    <RouterLink :to="{ name: 'Profile', params: { id: user?.id } }">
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
        <ScrollArea
            class="relative min-h-0 w-full flex-1 px-2"
                @update="library.more"
                @scroll="(_, top) => inset = top !== 0"
        >
            <div :class="cn(
                'absolute left-0 top-0 w-full h-10 z-10 pointer-events-none',
                'bg-linear-to-b from-black/50 to-transparent transition-opacity duration-150',
                (inset ? 'opacity-100' : 'opacity-0')
            )"/>
            <AnimateGroup class="relative flex flex-col pb-2">
                <RouterLink
                    v-for="item in library.items.value"
                    :key="item.id"
                    :to="{
                        name: item.type === 'PLAYLIST' ? 'Playlist' : 'Profile',
                        params: { id: item.object.id }
                    }"
                >
                    <LibraryContext :item="item">
                        <CoverCard
                            v-if="item.type === 'PLAYLIST'"
                            type="playlist"
                            :show-playing="true"
                            :playlist="item.object"
                        />
                        <ArtistCoverCard
                            v-else
                            :artist="item.object"
                        />
                    </LibraryContext>
                </RouterLink>
            </AnimateGroup>
        </ScrollArea>
    </div>
</template>
