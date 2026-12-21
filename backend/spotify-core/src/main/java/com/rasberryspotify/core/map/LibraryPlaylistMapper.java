package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.library.LibraryPlaylistResponse;
import com.rasberryspotify.core.entities.LibraryPlaylist;
import org.mapstruct.AfterMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = { PlaylistMapper.class })
public interface LibraryPlaylistMapper {

    @Mapping(source = "playlist.id", target = "playlistId")
    @Mapping(target = "isOwned", ignore = true)
    LibraryPlaylistResponse toResponse(LibraryPlaylist libraryPlaylist, @Context UUID currentUserId);

    @AfterMapping
    default void setIsOwned(@MappingTarget LibraryPlaylistResponse response,
                            LibraryPlaylist libraryPlaylist,
                            @Context UUID currentUserId) {
        if (libraryPlaylist.getPlaylist() != null
                && libraryPlaylist.getPlaylist().getOwner() != null) {
            response.setIsOwned(libraryPlaylist.getPlaylist().getOwner().getId().equals(currentUserId));
        } else {
            response.setIsOwned(false);
        }
    }
}