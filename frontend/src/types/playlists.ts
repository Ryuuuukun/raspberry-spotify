import type {User} from "@/types/user.ts";

export interface Playlist {
    id:          string;

    title:       string;
    description: string;
    coverArt:    string;
    visibility:  string;

    owner:       User
}

export interface PlaylistCreate {
    title:       string;
    description: string;
    coverArt:    string;
    visibility:  'public' | 'private' | 'unlisted';
}

export interface PlaylistUpdate {
    title:       string;
    description: string;
    coverArt:    string;
    visibility:  'public' | 'private' | 'unlisted';
}