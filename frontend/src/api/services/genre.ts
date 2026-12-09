import type {Genre} from "@/types/genre.ts";
import client from "@/api/axios.ts";

export const API_GENRE_URL = '/api/genres';

export function useGenre() {
    async function all(): Promise<Genre[]> {
        return (await client.get(API_GENRE_URL)).data as Genre[];
    }

    async function create(request: Genre): Promise<Genre> {
        return (await client.post(API_GENRE_URL, request)).data as Genre;
    }

    return {
        all,
        create
    };
}