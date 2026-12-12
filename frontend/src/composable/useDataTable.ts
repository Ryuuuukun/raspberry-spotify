import {ref, shallowRef} from "vue";

export function useDataTable<T>(loader: () => Promise<T[]>) {
    const data = shallowRef<T[]>([]);
    const loading = ref(false);
    const error = ref<string | null>(null);

    let requestID = 0;

    async function fetch() {
        const currentRequestID = ++requestID;

        loading.value = true;
        error.value = null;

        try {
            const result = await loader();
            if (currentRequestID === requestID) {
                return;
            }

            data.value = result;
        } catch (e) {
            if (currentRequestID !== requestID) {
                return;
            }

            error.value = e instanceof Error ?
                e.message : 'Не удалось загрузить данные';
            console.error(e);
        } finally {
            if (currentRequestID === requestID) {
                loading.value = false;
            }
        }
    }

    return {
        data,
        loading,
        error,
        fetch
    };
}