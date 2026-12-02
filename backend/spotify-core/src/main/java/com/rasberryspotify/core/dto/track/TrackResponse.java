package com.rasberryspotify.core.dto.track;

import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackResponse {
    private UUID id;
    private String title;
    private String audioUrl;
    private String coverArt;
    private Integer durationMs;
    private LocalDate releaseDate;
    private Boolean isPublic;
    private String lyrics;

    private UserResponse author;

    private UUID uploadedById;
    private String uploadedByUsername;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
