<script setup lang="ts" generic="TData extends RowData">
import {
    useTable,
    FlexRender,
} from '@tanstack/vue-table';
import type {
    ColumnDef,
    RowData,
} from '@tanstack/vue-table';
import {
    Table,
    TableHeader,
    TableBody,
    TableHead,
    TableRow,
    TableCell,
} from '@/components/ui/table';

import {Button} from '@/components/ui/button';
import {Input} from '@/components/ui/input';
import {dataTableFeatures} from "@/types/table.ts";

const props = withDefaults(
    defineProps<{
        columns: ColumnDef<typeof dataTableFeatures, TData>[]
        data: TData[]
        loading?: boolean
        searchable?: boolean
        pageSize?: number
    }>(),
    {
        loading: false,
        searchable: false,
        pageSize: 10,
    },
);

const table = useTable<typeof dataTableFeatures, TData>({
    features: dataTableFeatures,

    columns: props.columns,

    get data() {
        return props.data
    },

    initialState: {
        pagination: {
            pageIndex: 0,
            pageSize: props.pageSize,
        },
    },

    globalFilterFn: 'includesString',
});
</script>

<template>
    <div class="space-y-4">

        <!-- Search -->
        <div v-if="searchable">
            <Input
                placeholder="Поиск..."
                class="max-w-sm"
                :model-value="
          String(table.atoms.globalFilter.get() ?? '')
        "
                @update:model-value="(value) => table.setGlobalFilter(value)"
            />
        </div>

        <!-- Table -->
        <div class="rounded-md border">
            <Table>
                <TableHeader>
                    <TableRow
                        v-for="headerGroup in table.getHeaderGroups()"
                        :key="headerGroup.id"
                    >
                        <TableHead
                            v-for="header in headerGroup.headers"
                            :key="header.id"
                        >
                            <template v-if="!header.isPlaceholder">

                                <Button
                                    v-if="header.column.getCanSort()"
                                    type="button"
                                    variant="ghost"
                                    size="sm"
                                    @click="
                    header.column.getToggleSortingHandler()?.($event)
                  "
                                >
                                    <FlexRender :header="header" />

                                    <span class="ml-2">
                    {{
                                            header.column.getIsSorted() === 'asc'
                                                ? '↑'
                                                : header.column.getIsSorted() === 'desc'
                                                    ? '↓'
                                                    : '↕'
                                        }}
                  </span>
                                </Button>

                                <FlexRender
                                    v-else
                                    :header="header"
                                />

                            </template>
                        </TableHead>
                    </TableRow>
                </TableHeader>

                <TableBody>

                    <!-- Loading -->
                    <TableRow v-if="props.loading">
                        <TableCell
                            :colspan="props.columns.length"
                            class="h-24 text-center"
                        >
                            Загрузка...
                        </TableCell>
                    </TableRow>

                    <!-- Empty -->
                    <TableRow
                        v-else-if="table.getRowModel().rows.length === 0"
                    >
                        <TableCell
                            :colspan="props.columns.length"
                            class="h-24 text-center"
                        >
                            Нет данных
                        </TableCell>
                    </TableRow>

                    <!-- Rows -->
                    <template v-else>
                        <TableRow
                            v-for="row in table.getRowModel().rows"
                            :key="row.id"
                        >
                            <TableCell
                                v-for="cell in row.getAllCells()"
                                :key="cell.id"
                            >
                                <FlexRender :cell="cell" />
                            </TableCell>
                        </TableRow>
                    </template>

                </TableBody>
            </Table>
        </div>

        <!-- Pagination -->
        <div class="flex items-center justify-between">

            <div class="text-sm text-muted-foreground">
                Всего записей:
                {{ table.getFilteredRowModel().rows.length }}
            </div>

            <div class="flex items-center gap-2">

                <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    :disabled="!table.getCanPreviousPage()"
                    @click="table.previousPage()"
                >
                    Назад
                </Button>

                <span class="text-sm">
          {{ table.atoms.pagination.get().pageIndex + 1 }}
          /
          {{ Math.max(1, table.getPageCount()) }}
        </span>

                <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    :disabled="!table.getCanNextPage()"
                    @click="table.nextPage()"
                >
                    Далее
                </Button>

            </div>
        </div>

    </div>
</template>