package com.rasberryspotify.core.dto.playlist;

import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistTrackResponse {
    private TrackResponse track;

    private Integer position;

    private UserResponse addedBy;
    private OffsetDateTime addedAt;
}
