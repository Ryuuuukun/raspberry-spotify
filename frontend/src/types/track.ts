import type {Tag} from "@/types/tag.ts";
import type {Genre} from "@/types/genre.ts";
import type {User} from "@/types/user.ts";

export interface Track {
    id:         string;

    title:      string;
    author:     User;
    isPublic:   boolean;

    audioUrl:   string;
    coverArt:   string;

    durationMs: number;

    tags:       Tag[];
    genres:     Genre[];

    createdAt:  string;
    updatedAt:  string;
}

export interface TrackCreate {
    title:      string;

    fileKey:    string;
    coverArt?:  string;

    durationMs: number;

    genreIds:   string[];
    tagIds:     string[];
}

export interface TrackUpdate {
    title: string;

    audioUrl: string;
    coverArt: string;
    isPublic: boolean;

    durationMs: number;

    tagIds: string[];
    genreIds: string[];
}