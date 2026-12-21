import type {Playlist} from "@/types/playlist.ts";
import type {User} from "@/types/user.ts";

export interface LibraryItem {
    id:      string;

    object:  Playlist | User;

    type:    'PLAYLIST' | 'ARTIST';
    pined:   boolean;

    addedAt: string;
}