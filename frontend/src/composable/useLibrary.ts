import {type MessageCallback, socket} from "@/api/websocket.ts";
import type {StompSubscription} from "@stomp/stompjs";
import type {Playlist} from "@/types/playlists.ts";
import type {Page} from "@/types/page.ts";

import {usePageable} from "@/composable/usePageable.ts";
import {ref, watch} from "vue";
import {search} from "@/api/axios.ts";

let subscription: StompSubscription | undefined = undefined;
let listeners: MessageCallback[] = [];

export function useLibrary() {
    const { items, loading, pageable, fetch, more, refresh } = usePageable<Playlist>(
        async pageable => (await search.get('/api/search', {
            params: {
                q: query.value,
                type: 'PLAYLISTS',
                scope: 'OWN',

                page: pageable.page,
                size: pageable.size,
                sort: pageable.sort,
            }
        })).data.playlists as Page<Playlist>,
        {
            page: 0,
            size: 30,
            sort: 'updatedAt,desc'
        }
    );

    const query = ref('');

    watch(() => query.value, async () => await refresh());

    async function sort(value: string) {
        pageable.value.sort = value;
        await refresh();
    }

    const synchronizing = ref(false);
    const pending = ref(false);

    let timer: ReturnType<typeof setTimeout> | undefined = undefined;
    let subs: MessageCallback | undefined = undefined;

    function startSync() {
        if (!subscription) {
            subscription = socket.subscribe('/user/queue/library', event => {
                console.log('synced...');
                listeners.forEach(listener => listener(event));
            });
        }

        if (!subs) {
            subs = (_) => {
                if (synchronizing.value) {
                    pending.value = true;
                } else {
                    if (timer) clearTimeout(timer);
                    timer = setTimeout(() => {
                        runSync()
                            .catch(error => {
                                console.error('Library sync failed: ', error);
                            });
                    }, 150);
                }
            };
            listeners.push(subs);
        }
    }

    function stopSync() {
        listeners = listeners.filter(e => e !== subs);
        if (!timer) {
            clearTimeout(timer);
            timer = undefined;
        }

        if (listeners.length === 0) {
            subscription?.unsubscribe();
            subscription = undefined;
        }
    }

    async function runSync() {
        synchronizing.value = true;
        try {
            do {
                pending.value = false;
                await sync();
            } while (pending.value);
        } finally {
            synchronizing.value = false;
        }
    }

    async function sync() {
        const all = pageable.value.page;
        const synced: Playlist[] = [];

        for (let i = 0; i <= all; ++i) {
            const page = await fetch({
                page: i,
                size: pageable.value.size,
                sort: pageable.value.sort,
            });

            synced.push(...page.content);
            pageable.value.total = page.page.totalPages;
            if (i + 1 >= page.page.totalPages) {
                break;
            }
        }

        items.value = synced;
    }

    return {
        items,

        pageable,
        loading,
        query,

        refresh,
        more,
        sort,

        startSync,
        stopSync,
    }
}