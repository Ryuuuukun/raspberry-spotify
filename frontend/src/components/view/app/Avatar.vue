<script setup lang="ts">
import {UserRoundIcon} from '@lucide/vue';

import {cn} from "cn";

const props = withDefaults(defineProps<{
    src?:          string,
    imgClass?:     string;
    contentClass?: string;
}>(),
    {

    }
);
</script>

<template>
    <img v-if="!src"
         :class="cn(
                    'aspect-square rounded-full',
                    // 'transition-shadow duration-300 hover:shadow-[0_0_30px_rgba(255,255,255,0.25)]',
                    imgClass,
                )"
         src="https://i.pinimg.com/736x/45/37/58/4537588f7eeece9f96e083da85b98d1f.jpg"
         alt=""
    />
    <div v-else
         :class="cn(
                    'aspect-square rounded-full bg-muted',
                    'flex items-center justify-center',
                    imgClass,
                )"
    >
        <UserRoundIcon class="size-[45%]"/>
    </div>
</template>
