import type {User, UserUpdate} from "@/types/user.ts";
import {client} from "@/api/axios.ts";

export const API_USER_URL = '/api/users';

export function useUser() {
    async function updateMe(request: UserUpdate): Promise<User> {
        return (await client.post<User>(`${API_USER_URL}/me`, request)).data;
    }

    async function getMe(): Promise<User> {
        return (await client.get<User>(`${API_USER_URL}/me`)).data;
    }

    async function get(id: string): Promise<User> {
        return (await client.get<User>(`${API_USER_URL}/${id}`)).data;
    }

    return {
        updateMe,
        getMe,
        get
    }
}