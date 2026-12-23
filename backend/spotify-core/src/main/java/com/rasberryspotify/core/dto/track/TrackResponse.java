package com.rasberryspotify.core.dto.track;

import com.rasberryspotify.core.dto.user.UserResponse;
import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;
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

    private String coverKey;
    private String coverUrl;

    private Integer durationMs;
    private LocalDate releaseDate;
    private Boolean isPublic;
    private String lyrics;

    private Set<TagResponse> tags;
    private Set<GenreResponse> genres;

    private UserResponse author;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
