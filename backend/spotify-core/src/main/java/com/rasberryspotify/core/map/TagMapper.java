package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.entities.Tag;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TagMapper {
    TagResponse toResponse(Tag tag);
    List<TagResponse> toResponses(List<Tag> tags);
}
