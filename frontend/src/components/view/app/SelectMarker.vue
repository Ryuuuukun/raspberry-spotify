<script setup lang="ts">
import {ChevronsUpDownIcon, CheckIcon, PlusIcon} from '@lucide/vue';
import {
    Combobox,
    ComboboxAnchor,
    ComboboxGroup,
    ComboboxList,
    ComboboxItem,
    ComboboxTrigger,
    ComboboxInput,
    ComboboxEmpty, ComboboxSeparator
} from "@/components/ui/combobox";
import {Button} from "@/components/ui/button";

import type {Mark} from "@/types/mark.ts";
import {ref, watch} from "vue";

const selected = defineModel<Mark[]>({ default: () => [] });

const props = withDefaults(defineProps<{
    placeholder?: string;
    data: Mark[]
}>(), {
    placeholder: 'Выберите маркировку',
    data: () => []
});

const emits = defineEmits([
    'create',
    'update'
]);

const open = ref(false);
watch(open, (value, prev) => {
    if (prev && !value) {
        emits('update');
    }
});
</script>

<template>
    <Combobox v-model="selected" v-model:open="open" multiple by="name">
        <ComboboxAnchor as-child>
            <ComboboxTrigger as-child>
                <Button variant="outline" class="w-full justify-between">
                    <span class="truncate" :class="{ 'text-muted-foreground': selected.length === 0 }">
                        {{
                            selected.length > 0 ? selected.map(item => item.name).join(', ') : placeholder
                        }}
                    </span>
                    <ChevronsUpDownIcon class="opacity-50"/>
                </Button>
            </ComboboxTrigger>
        </ComboboxAnchor>
        <ComboboxList class="w-80 border-none">
            <ComboboxInput placeholder="Найти тег..."/>
            <ComboboxEmpty class="opacity-50">Список тегов пуст</ComboboxEmpty>
            <ComboboxGroup>
                <ComboboxItem v-for="item in data" :key="item.id" :value="item">
                    <div
                        class="border-input data-[selected=true]:border-primary data-[selected=true]:bg-primary data-[selected=true]:text-primary-foreground pointer-events-none size-4 shrink-0 rounded-[4px] border transition-all select-none *:[svg]:opacity-0 data-[selected=true]:*:[svg]:opacity-100"
                        :data-selected="selected.some(f => f.id === item.id)"
                    >
                        <CheckIcon class="size-3.5 text-current" />
                    </div>
                    {{ item.name }}
                </ComboboxItem>
            </ComboboxGroup>
            <ComboboxGroup>
                <ComboboxSeparator/>
                <Button variant="ghost" size="sm" class="w-full justify-start" @click.stop="$emit('create')">
                    <PlusIcon/>
                    Создать
                </Button>
            </ComboboxGroup>
        </ComboboxList>
    </Combobox>
</template>