export interface User {
    id:          string;

    keycloakId:  string;

    username:    string;
    displayName: string;

    bio:         string;

    avatarUrl:   string;
    avatarKey:   string;

    isPrivate:   boolean;
    isActive:    boolean;

    createdAt:   string;
    updatedAt:   string;
}

export interface UserUpdate {
    displayName?:  string;
    bio?:          string;

    avatarKey?:    string;

    isPrivate?:    boolean;
    isActive?:     boolean;

    deleteAvatar?: boolean;
}