package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.playlist.PlaylistTrackResponse;
import com.rasberryspotify.core.entities.PlaylistTrack;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = { TrackMapper.class, UserMapper.class })
public interface PlaylistTrackMapper {
    PlaylistTrackResponse toResponse(PlaylistTrack playlistTrack);
    List<PlaylistTrackResponse> toResponses(List<PlaylistTrack> playlistTracks);
}
