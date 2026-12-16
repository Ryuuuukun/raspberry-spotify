package com.rasberryspotify.core.dto.playlist;

import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistTracksUpdateRequest {
    private Set<UUID> tracks;
}
