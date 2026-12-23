CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    keycloak_id UUID UNIQUE NOT NULL,
    username VARCHAR(255) UNIQUE NOT NULL,
    display_name VARCHAR(255),
    bio TEXT,
    avatar_url VARCHAR(512),
    avatar_key VARCHAR(512),
    is_private BOOLEAN DEFAULT FALSE,
    show_status BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tracks  (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title         VARCHAR(255) NOT NULL,
    cover_key     VARCHAR(512),
    cover_url     VARCHAR(512),
    audio_url     VARCHAR(512) NOT NULL,
    lyrics        TEXT,
    duration_ms   INT NOT NULL,
    release_date  DATE,
    is_public     BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_by   UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tracks_uploaded_by ON tracks(uploaded_by);
CREATE INDEX IF NOT EXISTS idx_tracks_is_public   ON tracks(is_public) WHERE is_public = TRUE;

CREATE TABLE IF NOT EXISTS playlists (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title         VARCHAR(255) NOT NULL,
    description   TEXT,
    cover_key     VARCHAR(512),
    cover_url     VARCHAR(512),
    visibility    VARCHAR(20) NOT NULL DEFAULT 'public'
                  CHECK (visibility IN ('public', 'private', 'unlisted')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_playlists_owner ON playlists(owner_id);

CREATE TABLE IF NOT EXISTS playlist_tracks (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    playlist_id UUID NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
    track_id    UUID NOT NULL REFERENCES tracks(id)    ON DELETE CASCADE,
    position    INT  NOT NULL,
    added_by    UUID REFERENCES users(id) ON DELETE SET NULL,
    added_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (playlist_id, track_id)
);

CREATE INDEX IF NOT EXISTS idx_playlist_tracks_playlist_position
    ON playlist_tracks(playlist_id, position);

CREATE TABLE IF NOT EXISTS genres (
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS tags (
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS track_genres (
    track_id UUID REFERENCES tracks(id)  ON DELETE CASCADE,
    genre_id UUID REFERENCES genres(id) ON DELETE CASCADE,
    PRIMARY KEY (track_id, genre_id)
);

CREATE TABLE IF NOT EXISTS track_tags (
    track_id UUID REFERENCES tracks(id) ON DELETE CASCADE,
    tag_id   UUID REFERENCES tags(id)   ON DELETE CASCADE,
    PRIMARY KEY (track_id, tag_id)
);

CREATE TABLE IF NOT EXISTS playlist_genres (
    playlist_id UUID NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
    genre_id    UUID NOT NULL REFERENCES genres(id)    ON DELETE CASCADE,
    PRIMARY KEY (playlist_id, genre_id)
);

CREATE TABLE IF NOT EXISTS playlist_tags (
    playlist_id UUID NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
    tag_id      UUID NOT NULL REFERENCES tags(id)      ON DELETE CASCADE,
    PRIMARY KEY (playlist_id, tag_id)
);

CREATE TABLE IF NOT EXISTS library_items (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    playlist_id UUID REFERENCES playlists(id) ON DELETE CASCADE,
    artist_id   UUID REFERENCES users(id) ON DELETE CASCADE,

    type        VARCHAR(20) NOT NULL CHECK (type IN ('PLAYLIST', 'ARTIST')),
    pined       BOOLEAN DEFAULT FALSE,

    added_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_library_item_target CHECK (
        (type = 'PLAYLIST' AND playlist_id IS NOT NULL AND artist_id IS NULL) OR
        (type = 'ARTIST' AND artist_id IS NOT NULL AND playlist_id IS NULL)
    )
);

CREATE INDEX IF NOT EXISTS idx_library_items_user_feed
ON library_items (user_id, pined DESC, added_at DESC);

CREATE UNIQUE INDEX IF NOT EXISTS idx_library_items_unique_user_playlist
ON library_items (user_id, playlist_id)
WHERE playlist_id IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS idx_library_items_unique_user_artist
ON library_items (user_id, artist_id)
WHERE artist_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_library_items_playlist_id ON library_items (playlist_id) WHERE playlist_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_library_items_artist_id ON library_items (artist_id) WHERE artist_id IS NOT NULL;