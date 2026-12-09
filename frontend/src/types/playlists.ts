import type {User} from "@/types/user.ts";

export interface PlaylistTrack {
    id:         string;

    title:      string;
    audioUrl:   string;
    coverUrl:   string;

    position:   string;

    durationMs: number;

    author:     User;
    addedBy:    User;
}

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