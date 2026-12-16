import type {Track, TrackCreate, TrackUpdate} from "@/types/track.ts";
import type {Pageable, Page} from "@/types/page.ts";

import {client} from "@/api/axios.ts";

export const API_TRACK_URL = '/api/tracks';

export function useTrack() {
    async function create(request: TrackCreate): Promise<Track> {
        return (await client.post<Track>(API_TRACK_URL, request)).data;
    }

    async function my(pageable?: Pageable): Promise<Page<Track>> {
        return (await client.get<Page<Track>>(`${API_TRACK_URL}/my`, {
            params: {
                ...(pageable && {
                    page: pageable.page,
                    size: pageable.size,
                    sort: pageable.sort,
                })
            }
        })).data;
    }

    async function get(id: string): Promise<Track> {
        return (await client.get<Track>(`${API_TRACK_URL}/${id}`)).data;
    }

    async function update(id: string, request: TrackUpdate): Promise<Track> {
        return (await client.put<Track>(`${API_TRACK_URL}/${id}`, request)).data;
    }

    async function remove(id: string): Promise<boolean> {
        return (await client.delete<boolean>(`${API_TRACK_URL}/${id}`)).data;
    }

    return {
        create,
        update,
        remove,
        get,
        my
    };
}