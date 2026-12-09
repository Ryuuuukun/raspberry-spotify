package com.rasberryspotify.core.dto.playlist;

import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaylistTrackResponse {
    private UUID id;

    private String title;
    private String audioUrl;
    private String coverArt;

    private Integer position;

    private Integer durationMs;

    private UserResponse author;
    private UserResponse addedBy;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime addedAt;
}
