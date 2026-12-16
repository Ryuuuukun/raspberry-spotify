import type {Playlist, PlaylistCreate, PlaylistUpdate} from "@/types/playlists.ts";
import {client} from "@/api/axios.ts";

export const API_PLAYLIST_URL = '/api/playlists';

export function usePlaylist() {
    async function create(request: PlaylistCreate): Promise<Playlist> {
        return (await client.post(API_PLAYLIST_URL, request)).data as Playlist;
    }

    async function update(id: string, request: PlaylistUpdate): Promise<Playlist> {
        return (await client.patch(`${API_PLAYLIST_URL}/${id}`, request)).data as Playlist;
    }

    async function remove(id: string): Promise<void> {
        return (await client.delete(`${API_PLAYLIST_URL}/${id}`));
    }

    async function get(id: string): Promise<Playlist> {
        return (await client.get(`${API_PLAYLIST_URL}/${id}`)).data as Playlist;
    }

    return { create, update, remove, get };
}