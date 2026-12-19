import {reactive, ref} from "vue";

const openQueue = ref(false);

export function useHome() {
    return reactive({
        openQueue,
    });
}