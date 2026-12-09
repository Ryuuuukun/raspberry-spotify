package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.playlist.PlaylistTrackResponse;
import com.rasberryspotify.core.entities.PlaylistTrack;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = { UserMapper.class })
public interface PlaylistTrackMapper {
    @Mapping(source = "track.id",         target = "id")
    @Mapping(source = "track.title",      target = "title")
    @Mapping(source = "track.audioUrl",   target = "audioUrl")
    @Mapping(source = "track.coverArt",   target = "coverArt")
    @Mapping(source = "track.durationMs", target = "durationMs")
    @Mapping(source = "track.uploadedBy", target = "author")
    @Mapping(source = "track.createdAt",  target = "createdAt")
    @Mapping(source = "track.updatedAt",  target = "updatedAt")
    PlaylistTrackResponse toResponse(PlaylistTrack playlistTrack);
    List<PlaylistTrackResponse> toResponses(List<PlaylistTrack> playlistTracks);
}
