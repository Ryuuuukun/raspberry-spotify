package com.rasberryspotify.core.dto.playlist;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistResponse {
    private UUID id;

    private String title;
    private String description;
    private String coverArt;
    private String visibility;
    private Set<TagResponse> tags;
    private Set<GenreResponse> genres;

    private Set<TagResponse> tags;
    private Set<GenreResponse> genres;

    private UserResponse owner;

    private List<PlaylistTrackResponse> tracks;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
