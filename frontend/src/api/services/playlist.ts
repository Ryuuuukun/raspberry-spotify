import type {Playlist, PlaylistCreate, PlaylistUpdate, PlaylistUpdateTracks} from "@/types/playlists.ts";
import {client} from "@/api/axios.ts";

export const API_PLAYLIST_URL = '/api/playlists';

export function usePlaylist() {
    async function create(request: PlaylistCreate): Promise<Playlist> {
        return (await client.post<Playlist>(API_PLAYLIST_URL, request)).data;
    }

    async function update(id: string, request: PlaylistUpdate): Promise<Playlist> {
        return (await client.patch<Playlist>(`${API_PLAYLIST_URL}/${id}`, request)).data;
    }

    async function addTracks(id: string, request: PlaylistUpdateTracks): Promise<Playlist> {
        return (await client.post<Playlist>(`${API_PLAYLIST_URL}/items/${id}`, request)).data;
    }

    async function removeTracks(id: string, request: PlaylistUpdateTracks): Promise<Playlist> {
        return (await client.delete<Playlist>(`${API_PLAYLIST_URL}/items/${id}`, { data: request })).data;
    }

    async function remove(id: string): Promise<void> {
        return (await client.delete(`${API_PLAYLIST_URL}/${id}`));
    }

    async function get(id: string): Promise<Playlist> {
        return (await client.get<Playlist>(`${API_PLAYLIST_URL}/${id}`)).data;
    }

    return { create, update, addTracks, removeTracks, remove, get };
}