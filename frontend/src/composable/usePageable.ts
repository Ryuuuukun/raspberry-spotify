import type {Page, Pageable} from "@/types/page.ts";
import {ref, shallowRef} from "vue";

export function usePageable<T>(fetch: (pageable: Pageable) => Promise<Page<T>>) {
    const loading = ref<boolean>(false);
    const items = shallowRef<T[]>([]);
    const pageable = ref<Pageable & { total: number }>({
        page: 0,
        size: 20,
        total: -1,
        sort: ''
    });

    async function more() {
        if (!loading.value && (pageable.value.page < pageable.value.total || pageable.value.total === -1)) {
            loading.value = true;
            try {
                const { content, page } = await fetch(pageable.value);
                items.value.push(...content);
                pageable.value.page++;
                pageable.value.total = page.totalPages;
            } finally {
                loading.value = false;
            }
        }
    }

    return {
        loading,
        pageable,

        items,

        more
    }
}