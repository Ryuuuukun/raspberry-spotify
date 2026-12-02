export interface Author {
    id: string;

    displayName?: string;
    username: string;

    avatarUrl?: string;
}

export interface Track {
    id: string;

    author: Author;

    title: string;
    description?: string;
}

export type RepeatMode = 'none' | 'all' | 'one';

export interface PlayerState {
    currentTrack: Track | null;

    isPlaying: boolean;
    isPaused: boolean;

    time: number;
    volume: number;
    duration: number;
    repeat: RepeatMode;
    shuffle: boolean;
}