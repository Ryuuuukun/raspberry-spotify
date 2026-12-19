import type {Page, Pageable} from "@/types/page.ts";
import {ref, shallowRef, triggerRef, watch} from "vue";

export function usePageable<T>(
    fetch: (pageable: Pageable) => Promise<Page<T>>,
    pages: Pageable = { page: 0, size: 30, sort: '' }
) {
    const loading = ref(false);
    const pageable = ref<Pageable & { total: number}>({
        ...pages,
        total: -1,
    });

    const items = shallowRef<T[]>([]);

    async function more() {
        if (pageable.value.total !== -1 && (loading.value || pageable.value.page >= pageable.value.total)) {
            return;
        }

        loading.value = true;
        try {
            const page = await fetch(pageable.value);

            items.value.push(...page.content);
            triggerRef(items);

            pageable.value.page += 1;
            pageable.value.total = page.page.totalPages;
        } finally {
            loading.value = false;
        }
    }

    async function _refresh() {
        loading.value = true;
        try {
            pageable.value.page = 0;
            pageable.value.total = -1;
            const page = await fetch(pageable.value);

            items.value = page.content;
            triggerRef(items);

            pageable.value.page = page.page.totalPages;
        } finally {
            loading.value = false;
        }
    }

    async function refresh() {
        if (!loading.value) {
            await _refresh();
        } else {
            watch(() => loading.value, async value => {
                if (!value) {
                    await _refresh();
                }
            });
        }
    }

    return {
        pageable,
        loading,

        items,

        refresh,
        fetch,
        more,
    }
}