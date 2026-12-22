import type {LibraryItem} from "@/types/library.ts";
import type {Page} from "@/types/page.ts";

import {usePageable} from "@/composable/usePageable.ts";
import {useSynced} from "@/composable/useSynced.ts";
import {client} from "@/api/axios.ts";

import {ref, watch} from "vue";

export function useLibrary() {
    const { items, loading, pageable, fetch, more, refresh } = usePageable<LibraryItem>(
        async pageable => (await client.get<Page<LibraryItem>>('/api/library', {
            params: {
                page: pageable.page,
                size: pageable.size,
                sort: pageable.sort
            },
            paramsSerializer: {
                indexes: null
            }
        })).data,
        {
            page: 0,
            size: 30,
            sort: ['pined,desc', 'addedAt,desc']
        }
    );

    const query = ref('');

    watch(() => query.value, async () => await refresh());

    async function sort(value: string | string[]) {
        pageable.value.sort = value;
        await refresh();
    }

    const synchronization = useSynced<LibraryItem[]>({
        destination: '/user/queue/library',
        target: items,
        enabled: false,
        debounceMs: 150,
        update: async () => {
            const loadedPages = pageable.value.page;
            const synced: LibraryItem[] = [];

            for (let pageIndex = 0; pageIndex < loadedPages; pageIndex++) {
                const page = await fetch({
                    page: pageIndex,
                    size: pageable.value.size,
                    sort: pageable.value.sort,
                });

                synced.push(...page.content);
                pageable.value.total = page.page.totalPages;

                if (pageIndex + 1 >= page.page.totalPages) {
                    break;
                }
            }

            return synced;
        },
        onError: error => console.error('Library sync failed:', error),
    });

    return {
        items,

        pageable,
        loading,
        query,

        refresh,
        more,
        sort,

        synchronizing: synchronization.syncing,
        startSync: synchronization.start,
        stopSync: synchronization.stop,
    }
}