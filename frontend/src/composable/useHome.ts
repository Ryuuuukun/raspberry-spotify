import {ref} from "vue";

const hideLibrary = ref(false);

export function useHome() {
    return {
        hideLibrary
    };
}