package com.rasberryspotify.core.dto.library;

import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LibraryPlaylistResponse {
    private UUID id;
    private UUID playlistId;
    private PlaylistResponse playlist;
    private OffsetDateTime addedAt;
    private Boolean isOwned;
}