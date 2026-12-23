package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.dto.track.TrackUpdateRequest;
import com.rasberryspotify.core.entities.Track;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = { UserMapper.class, GenreMapper.class, TagMapper.class })
public interface TrackMapper {
    @Mapping(source = "uploadedBy", target = "author")
    TrackResponse toResponse(Track track);
    List<TrackResponse> toResponses(List<Track> tracks);

    @Mapping(target = "genres", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "coverKey", ignore = true)
    @Mapping(target = "coverUrl", ignore = true)
    void updateTrackFromRequest(TrackUpdateRequest request, @MappingTarget Track track);
}
