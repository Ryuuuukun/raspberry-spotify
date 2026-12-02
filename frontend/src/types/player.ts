export interface Track {
    id: string;

    title: string;
    description?: string;

    src: string;
    duration: number;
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