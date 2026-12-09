import type {Track, TrackCreate, TrackUpdate} from "@/types/track.ts";
import client from "@/api/axios.ts";

export const API_TRACK_URL = '/api/tracks';

export function useTrack() {
    async function create(request: TrackCreate): Promise<Track> {
        return (await client.post(API_TRACK_URL, request)).data as Track;
    }

    async function my(): Promise<Track[]> {
        return (await client.get(`${API_TRACK_URL}/my`)).data as Track[];
    }

    async function get(id: string): Promise<Track> {
        return (await client.get(`${API_TRACK_URL}/${id}`)).data as Track;
    }

    async function update(id: string, request: TrackUpdate): Promise<Track> {
        return (await client.put(`${API_TRACK_URL}/${id}`, request)).data as Track;
    }

    async function remove(id: string): Promise<void> {
        return (await client.delete(`${API_TRACK_URL}/${id}`));
    }

    return {
        create,
        update,
        remove,
        get,
        my
    };
}