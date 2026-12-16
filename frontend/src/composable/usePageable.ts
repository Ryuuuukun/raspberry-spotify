import type { Page, Pageable } from "@/types/page.ts";
import { ref, shallowRef, triggerRef } from "vue";

export function usePageable<T>(fetch: (pageable: Pageable) => Promise<Page<T>>) {
    const loading = ref(false);
    const items = shallowRef<T[]>([]);

    const pageable = ref<Pageable & { total: number }>({
        page: 0,
        size: 20,
        total: -1,
        sort: ''
    });

    async function refresh() {
        pageable.value.page = 0;
        pageable.value.total = -1;

        const response = await load();
        if (!response) return;

        items.value = response.content;

        pageable.value.page = response.page.number + 1;
        pageable.value.total = response.page.totalPages;
    }

    async function load() {
        if (loading.value) return;

        loading.value = true;

        try {
            return await fetch(pageable.value);
        } catch (e) {
            console.error(e);
        } finally {
            loading.value = false;
        }
    }

    async function more() {
        if (
            pageable.value.total !== -1 &&
            pageable.value.page >= pageable.value.total
        ) return;

        const response = await load();
        if (!response) return;

        items.value.push(...response.content);
        triggerRef(items);

        pageable.value.page = response.page.number + 1;
        pageable.value.total = response.page.totalPages;
    }

    return {
        loading,
        pageable,

        items,

        refresh,
        more
    };
}