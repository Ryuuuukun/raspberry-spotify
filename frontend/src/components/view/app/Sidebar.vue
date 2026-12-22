<script setup lang="ts">
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuSeparator
} from "@/components/ui/dropdown-menu";
import {PlusIcon, SearchIcon, LibraryIcon, UserRoundIcon, CircleUserRoundIcon, LogOutIcon} from "@lucide/vue";
import {Tooltip, TooltipTrigger, TooltipContent} from "@/components/ui/tooltip";
import {ScrollArea} from "@/components/ui/scroll-area";
import {Button} from "@/components/ui/button";

import type {User} from "@/types/user.ts";

import LibraryCoverCard from "@/components/view/app/cards/library/LibraryCoverCard.vue";
import LibraryContext from "@/components/view/app/context/LibraryContext.vue";
import CreateContext from "@/components/view/app/context/CreateContext.vue";
import AnimateGroup from "@/components/view/app/effect/AnimateGroup.vue";
import UploadIcon from "@/components/icon/UploadIcon.vue";
import Avatar from "@/components/view/app/Avatar.vue";

import {useAuthStore} from "@/stores/auth.ts";
import {useLibrary} from "@/composable/useLibrary.ts";
import {useUser} from "@/api/services/users.ts";

import {onMounted, onUnmounted, ref} from "vue";
import {useRoute} from "vue-router";
import {cn} from "cn";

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
                <Tooltip>
                    <TooltipTrigger as-child>
                        <RouterLink
                            :to="{ name: 'Uploaded' }"
                            class="p-2 rounded-lg hover:bg-muted/50"
                        >
                            <UploadIcon class="w-full h-full size-14 rounded-lg"/>
                        </RouterLink>
                    </TooltipTrigger>
                    <TooltipContent side="right" :side-offset="8" class="bg-muted/50 backdrop-blur-2xl shadow-2xl">
                        <p class="text-base font-semibold text-foreground">Добавленные файлы</p>
                        <p class="text-sm text-foreground/50">{{ user?.displayName ?? user?.username }}</p>
                    </TooltipContent>
                </Tooltip>
                <RouterLink
                    v-for="item in library.items.value"
                    :key="item.id"
                    :to="{
                        name: item.type === 'PLAYLIST' ? 'Playlist' : 'Profile',
                        params: { id: item.object.id }
                    }"
                >
                    <LibraryContext :item="item">
                        <LibraryCoverCard :item="item"/>
                    </LibraryContext>
                </RouterLink>
            </AnimateGroup>
        </ScrollArea>
    </div>
</template>
