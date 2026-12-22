package com.rasberryspotify.core.dto.library;

import org.springframework.data.domain.Page;

import java.time.OffsetDateTime;
import java.util.UUID;

public record LibraryResponse(
        UUID id,
        UUID userId,
        OffsetDateTime createdAt,
        Page<LibraryPlaylistResponse> playlists
) {}