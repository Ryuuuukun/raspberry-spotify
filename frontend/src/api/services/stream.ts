import {client} from "@/api/axios.ts";

export const API_STREAM_COVER_URL = '/api/stream/covers';
export const API_STREAM_TRACK_URL = '/api/stream/tracks';

export function useStream() {
    async function cover(key: string): Promise<string> {
        return (await client.get<string>(`${API_STREAM_COVER_URL}/${key}}`)).data;
    }

    return {
        cover
    };
}