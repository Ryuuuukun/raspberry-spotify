<script setup>
import {Button} from "@/components/ui/button/index.ts";
import {useRouter} from "vue-router";

import {ADMIN_MENU_ITEMS} from "@/composable/admin/useAdminPanel.ts";

const router = useRouter();

</script>

<template>
    <div class="flex flex-col p-4 gap-6 w-80 h-full rounded-lg bg-background">
        <div v-for="category in ADMIN_MENU_ITEMS" class="flex flex-col gap-1">
            <p class="text-sm font-medium text-muted-foreground/75">{{ category.name }}</p>
            <Button
                v-for="item in category.items"
                :key="item.id"
                :variant="item.to === router.currentRoute.name ? 'secondary' : 'ghost'"
                class="opacity-75 hover:opacity-100 justify-start"
                :class="{ 'opacity-100': item.to === router.currentRoute.name }"
            >
                <component :is="item.icon"/>
                <p>{{ item.label }}</p>
            </Button>
        </div>
    </div>
</template>