import {useAuthStore} from "@/stores/auth.ts";
import axios from "axios";

export const client = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000,
});

client.interceptors.request.use(async config => {
    const auth = useAuthStore();
    const token = await auth.getAccessToken();

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

export const search = axios.create({
    baseURL: 'http://localhost:8090',
    timeout: 10000,
});


search.interceptors.request.use(async config => {
    const auth = useAuthStore();
    const token = await auth.getAccessToken();

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});