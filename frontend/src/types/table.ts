import {
    tableFeatures,

    columnFilteringFeature,
    globalFilteringFeature,
    rowSortingFeature,
    rowPaginationFeature,

    createFilteredRowModel,
    createSortedRowModel,
    createPaginatedRowModel,

    filterFn_includesString,

    sortFn_alphanumeric,
    sortFn_text,
    sortFn_basic,
} from '@tanstack/vue-table'

export const dataTableFeatures = tableFeatures({
    columnFilteringFeature,
    globalFilteringFeature,
    rowSortingFeature,
    rowPaginationFeature,

    filteredRowModel: createFilteredRowModel(),
    sortedRowModel: createSortedRowModel(),
    paginatedRowModel: createPaginatedRowModel(),

    filterFns: {
        includesString: filterFn_includesString,
    },

    sortFns: {
        alphanumeric: sortFn_alphanumeric,
        text: sortFn_text,
        basic: sortFn_basic,
    },
});

export type DataTableFeatures = typeof dataTableFeatures