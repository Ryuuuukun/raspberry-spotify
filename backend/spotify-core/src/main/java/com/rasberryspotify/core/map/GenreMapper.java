package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.entities.Genre;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GenreMapper {
    GenreResponse toResponse(Genre genre);
    List<GenreResponse> toResponses(List<Genre> genres);
}
