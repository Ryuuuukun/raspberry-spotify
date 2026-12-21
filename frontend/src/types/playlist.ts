import type {User} from "@/types/user.ts";
import type {Track} from "@/types/track.ts";
import type {Tag} from "@/types/tag.ts";
import type {Genre} from "@/types/genre.ts";

export interface PlaylistTrack {
    track:    Track;

    position: number;

    addedBy:  User;
    addedAt:  string;
}

export interface Playlist {
    id:          string;

    title:       string;
    description: string;

    coverKey:    string;
    coverUrl:    string;

    visibility:  'public' | 'private' | 'unlisted';

    tags:        Tag[];
    genres:      Genre[];

    owner:       User;

    tracks:      PlaylistTrack[];

    createdAt:   string;
    updatedAt:   string;
}

export interface PlaylistCreate {
    title:       string;
    description?: string;

    coverKey?:    string;

    visibility:  'public' | 'private' | 'unlisted';

    tagIds?:      string[];
    genreIds?:    string[];
}

export interface PlaylistUpdate {
    title?:       string;
    description?: string;

    coverKey?:    string;

    visibility?:  'public' | 'private' | 'unlisted';

    tagIds?:      string[];
    genreIds?:    string[];

    deleteCover?: boolean;
}

export interface PlaylistUpdateTracks {
    tracks: string[];
}