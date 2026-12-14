import {ref} from "vue";

const hideLibrary = ref(false);
const hideHeader = ref(false);

export function useHome() {
    return {
        hideLibrary,
        hideHeader,
    };
}