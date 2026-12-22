import {
    onScopeDispose,
    ref,
    toValue,
    watch,
    type MaybeRefOrGetter,
    type Ref,
} from 'vue';

import {socket} from '@/api/websocket.ts';

export interface UseSyncedOptions<T> {
    destination: MaybeRefOrGetter<string | null | undefined>;
    target: Ref<T>;
    update: (current: T, destination: string) => Promise<T>;
    debounceMs?: number;
    enabled?: boolean;
    immediate?: boolean;
    onError?: (error: unknown) => void;
}

export function useSynced<T>(options: UseSyncedOptions<T>) {
    const syncing = ref(false);
    const enabled = ref(options.enabled ?? true);

    const debounceMs = options.debounceMs ?? 150;
    const onError = options.onError ?? ((error: unknown) => {
        console.error('Synchronization failed:', error);
    });

    let currentDestination: string | undefined;
    let generation = 0;
    let timer: ReturnType<typeof setTimeout> | undefined;
    let unsubscribe: (() => void) | undefined;
    let pending = false;
    let running: Promise<void> | null = null;

    function clearTimer(): void {
        if (timer !== undefined) {
            clearTimeout(timer);
            timer = undefined;
        }
    }

    function detach(): void {
        unsubscribe?.();
        unsubscribe = undefined;
    }

    function schedule(delay = debounceMs): void {
        if (!enabled.value || !currentDestination) return;

        clearTimer();
        timer = setTimeout(() => {
            timer = undefined;
            void synchronize().catch(() => {
                // The error is already reported through onError.
            });
        }, delay);
    }

    async function synchronize(): Promise<void> {
        if (!enabled.value || !currentDestination) return;

        pending = true;
        if (running) return running;

        running = (async () => {
            syncing.value = true;
            let firstError: unknown;

            try {
                while (pending) {
                    pending = false;

                    const destination: string = currentDestination;
                    const currentGeneration = generation;
                    if (!enabled.value || !destination) break;

                    try {
                        const updated = await options.update(
                            options.target.value,
                            destination,
                        );

                        // Ignore a response belonging to a destination that has since changed.
                        if (
                            enabled.value &&
                            currentGeneration === generation &&
                            destination === currentDestination
                        ) {
                            options.target.value = updated;
                        }
                    } catch (error) {
                        firstError ??= error;
                        onError(error);
                    }
                }
            } finally {
                syncing.value = false;
                running = null;
            }

            if (firstError !== undefined) {
                throw firstError;
            }
        })();

        return running;
    }

    const stopWatching = watch(
        [() => toValue(options.destination), enabled],
        ([destination, isEnabled]) => {
            generation++;
            clearTimer();
            detach();
            pending = false;

            currentDestination = isEnabled && destination
                ? destination
                : undefined;

            if (!currentDestination) return;

            const watchedDestination = currentDestination;
            const subscription = socket.subscribe(watchedDestination, () => {
                // Ignore messages from a destination that is no longer active.
                if (currentDestination === watchedDestination) {
                    schedule();
                }
            });

            unsubscribe = () => subscription.unsubscribe();

            if (options.immediate) {
                schedule(0);
            }
        },
        {immediate: true, flush: 'sync'},
    );

    function start(): void {
        enabled.value = true;
    }

    function stop(): void {
        enabled.value = false;
        generation++;
        currentDestination = undefined;
        clearTimer();
        detach();
        pending = false;
    }

    onScopeDispose(() => {
        stop();
        stopWatching();
    });

    return {
        target: options.target,

        syncing,

        sync: synchronize,
        start,
        stop,
    };
}
