import type {Playlist} from "@/types/playlist.ts";
import type {User} from "@/types/user.ts";

interface BaseLibraryItem {
    id: string;
    pined: boolean;
    addedAt: string;
}

export type LibraryItem = BaseLibraryItem & (
    | {
        type:   'PLAYLIST';
        object: Playlist;
    }
    | {
        type:  'ARTIST';
        object: User;
    }
);