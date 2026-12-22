import type {Genre, GenreCreate} from "@/types/genre.ts";
import {client} from "@/api/axios.ts";

export const API_GENRE_URL = '/api/genres';

export function useGenre() {
    async function all(): Promise<Genre[]> {
        return (await client.get<Genre[]>(API_GENRE_URL)).data;
    }

    async function create(request: GenreCreate): Promise<Genre> {
        return (await client.post<Genre>(API_GENRE_URL, request)).data;
    }

    return {
        all,
        create
    };
}