<script setup lang="ts">
import {Button} from "@/components/ui/button";
import {ScrollArea} from "@/components/ui/scroll-area";
import {
    DropdownMenu,
    DropdownMenuTrigger,
    DropdownMenuContent,
    DropdownMenuGroup,
    DropdownMenuItem, DropdownMenuSeparator
} from "@/components/ui/dropdown-menu";
import {
    LayoutGridCirclesIcon,
    LibraryBigIcon,
    UploadIcon,
    TagsIcon,
    ClipboardPenIcon,
    FlagIcon,
    CircleLetterCIcon,
    EllipsisVertical,
    UsersRoundIcon,
    ShieldLockIcon,
    ClockIcon,
    LogOutIcon,
    BellIcon,
    UserIcon
} from '@lucide/vue';


import {useRoute} from "vue-router";

const route = useRoute();

const items = [
    {
        items: [
            {
                name: 'Обзор',
                to: 'AdminOverview',
                icon: LayoutGridCirclesIcon
            }
        ]
    },
    {
        name: 'Управлением контентом',
        items: [
            {
                name: 'Музыкальный каталог',
                to: 'AdminMusic',
                icon: LibraryBigIcon
            },
            {
                name: 'Загрузки',
                to: 'AdminUploads',
                icon: UploadIcon
            },
            {
                name: 'Жанры и категории',
                to: 'AdminTags',
                icon: TagsIcon
            }
        ]
    },
    {
        name: 'Модерация и безопасность',
        items: [
            {
                name: 'Модерация',
                to: 'Admin',
                icon: ClipboardPenIcon
            },
            {
                name: 'Жалобы и нарушения',
                to: 'Admin',
                icon: FlagIcon
            },
            {
                name: 'Авторские права',
                to: 'Admin',
                icon: CircleLetterCIcon
            }
        ]
    },
    {
        name: 'Пользователи и доступ',
        items: [
            {
                name: 'Пользователи',
                to: 'Admin',
                icon: UsersRoundIcon
            },
            {
                name: 'Роли и права',
                to: 'Admin',
                icon: ShieldLockIcon
            }
        ]
    },
    {
        name: 'Система',
        items: [
            {
                name: 'Журнал действий',
                to: 'Admin',
                icon: ClockIcon
            }
        ]
    }
];
</script>

<template>
    <div class="h-full w-70 shrink-0 flex flex-col p-2">
        <ScrollArea>
            <div
                v-for="category in items"
                :key="category.name"

                class="flex flex-col gap-1 pb-5"
            >
                <p class="font-bold text-xs mb-2 text-muted-foreground">{{ category.name }}</p>
                <RouterLink
                    v-for="item in category.items"
                    :key="item.to"

                    :to="{ name: item.to }"

                    class="flex w-full"
                >
                    <Button
                        class="w-full justify-start opacity-75"
                        :class="{ 'opacity-100': (item.to === route.name) }"
                        :variant="item.to === route.name ? 'default' : 'ghost'"
                    >
                        <component v-if="item.icon" :is="item.icon"/>
                        <p>{{ item.name }}</p>
                    </Button>
                </RouterLink>
            </div>
        </ScrollArea>
        <DropdownMenu>
            <DropdownMenuTrigger class="w-full">
                <Button
                    class="w-full justify-start py-6"
                    variant="ghost"
                >
                    <div class="w-full text-left">
                        <p class="font-medium text-md">shadcn</p>
                        <p class="font-normal text-xs text-muted-foreground">m@example.com</p>
                    </div>
                    <EllipsisVertical/>
                </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent side="right" align="end">
                <DropdownMenuGroup>
                    <DropdownMenuItem>
                        <UserIcon/>
                        <p>Аккаунт</p>
                    </DropdownMenuItem>
                    <DropdownMenuItem>
                        <BellIcon/>
                        <p>Уведомления</p>
                    </DropdownMenuItem>
                </DropdownMenuGroup>
                <DropdownMenuSeparator/>
                <DropdownMenuGroup>
                    <DropdownMenuItem variant="destructive">
                        <LogOutIcon/>
                        <p>Выйти из аккаунта</p>
                    </DropdownMenuItem>
                </DropdownMenuGroup>
            </DropdownMenuContent>
        </DropdownMenu>
    </div>
</template>