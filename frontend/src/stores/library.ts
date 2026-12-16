import type {StompSubscription} from "@stomp/stompjs";
import type {Playlist} from "@/types/playlists.ts";

import {defineStore} from "pinia";
import {computed, ref, watch} from "vue";

import {search} from "@/api/axios.ts";
import {socket} from "@/api/websocket.ts";
import type {Pageable} from "@/types/page.ts";

export const useLibraryStore = defineStore('library', () => {
    const pages = ref(new Map<number, Playlist[]>());
    const items = computed(() => Array.from(pages.value.values()).flat() as Playlist[]);

    const query = ref<string>('');
    watch(query, async () => {
        clear();
        await load();
    });

    const pageable = ref<Pageable & { total: number }>({
        page:  0,
        size:  20,
        total: 0,
        sort:  ''
    });

    const state = ref({
        loading: false
    });

    function clear() {
        pageable.value.page = 0;
        pages.value.clear();
    }

    async function load(
        page = pageable.value.page,
        size = pageable.value.size
    ) {
        state.value.loading = true;
        try {
            const response = (await search.get('/api/search', {
                params: {
                    q: query.value,
                    type: 'PLAYLISTS',
                    scope: 'OWN',

                    page,
                    size,
                    sort: pageable.value.sort
                }
            })).data.playlists;

            pages.value.set(page, response.content);
            pageable.value.total = response.page.totalPages;
        } catch (error) {
            throw error;
        } finally {
            state.value.loading = false;
        }
    }

    async function more() {
        if (pageable.value.page < pageable.value.total) {
            await load(++pageable.value.page);
        }
    }

    async function changeSort(sort: string) {
        pageable.value.sort = sort;
        pageable.value.page = 0;

        clear();
        await load();
    }

    async function changeSize(size: number) {
        pageable.value.page = 0;
        pageable.value.size = size;

        clear();
        await load();
    }

    // synchronize

    const synchronizing = ref(false);
    const pending = ref(false);

    let timer: number | null                        = null;
    let promise: Promise<void> | null               = null;
    let subscription: StompSubscription | undefined = undefined;

    async function startSync() {
        if (subscription) return;
        subscription = socket.subscribe('/user/queue/library', _ => {
            if (synchronizing.value) {
                pending.value = true;
            } else {
                if (timer) clearTimeout(timer);
                timer = setTimeout(() => {
                    synchronize()
                        .catch(error => {
                            console.error('Library sync failed: ', error);
                        });
                    }, 120);
            }
        });
    }

    function stopSync() {
        if (timer) clearTimeout(timer);
        subscription?.unsubscribe();
    }

    async function synchronize() {
        if (promise) {
            pending.value = true;
        } else {
            promise = runSynchronization()
                .finally(() => {
                    promise = null;
                });
        }

        return promise;
    }

    async function runSynchronization() {
        if (synchronizing.value) {
            pending.value = true;
            return;
        }

        synchronizing.value = true;
        try {
            do {
                pending.value = false;

                let indices = [...pages.value.keys()];
                if (!indices.length) {
                    indices = [0];
                }

                for (const index of indices) {
                    await load(index);
                }
            } while (pending.value);
        } catch (error) {
            throw error;
        } finally {
            synchronizing.value = false;
        }

        if (pending.value) {
            await synchronize();
        }
    }

    return {
        pages,
        items,
        query,

        state,
        pageable,

        clear,
        load,
        more,

        changeSort,
        changeSize,

        startSync,
        stopSync,
    }
});