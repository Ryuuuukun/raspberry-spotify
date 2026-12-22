<script setup lang="ts">
import {Tooltip, TooltipContent, TooltipTrigger} from "@/components/ui/tooltip";

import Avatar from "@/components/view/app/Avatar.vue";

import type {User} from "@/types/user.ts";

import {useRoute} from "vue-router";
import {computed} from "vue";
import {cn} from "cn";

const props = defineProps<{
    artist: User
}>();

const route = useRoute();

const opened = computed(() => route.name === 'Profile' && route.params.id === props.artist.id)
</script>

<template>
    <Tooltip>
        <TooltipTrigger>
            <div
                :class="cn(
                    'w-full aspect-square rounded-lg hover:bg-accent/50 cursor-pointer p-2',
                    'transition-[padding] duration-150 ease-in-out',
                    (opened) && 'p-1'
                )"
            >
                <Avatar
                    :src="artist.avatarUrl"
                />
            </div>
        </TooltipTrigger>
        <TooltipContent side="right" :side-offset="8" class="bg-muted/50 backdrop-blur-2xl shadow-2xl">
            <p class="font-semibold text-base text-foreground">{{ artist.displayName ?? artist.username }}</p>
            <p class="text-sm text-muted-foreground">Исполнитель</p>
        </TooltipContent>
    </Tooltip>

</template>