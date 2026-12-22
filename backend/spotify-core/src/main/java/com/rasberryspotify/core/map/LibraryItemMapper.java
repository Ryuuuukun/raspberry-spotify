package com.rasberryspotify.core.map;

import com.rasberryspotify.core.dto.library.LibraryItemResponse;
import com.rasberryspotify.core.entities.LibraryItem;
import com.rasberryspotify.core.entities.Playlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = { Playlist.class })
public abstract class LibraryItemMapper {
    @Autowired
    protected PlaylistMapper playlistMapper;

    @Autowired
    protected UserMapper userMapper;

    @Mapping(target = "object", source = "item", qualifiedByName = "mapTargetObject")
    public abstract LibraryItemResponse toResponse(LibraryItem item);
    public abstract List<LibraryItemResponse> toResponses(List<LibraryItem> items);

    @Named("mapTargetObject")
    protected Object mapTargetObject(LibraryItem item) {
        if (item == null || item.getType() == null) {
            return null;
        }

        return switch (item.getType()) {
            case PLAYLIST -> playlistMapper.toResponse(item.getPlaylist());
            case ARTIST   -> userMapper.toResponse(item.getArtist());
        };
    }
}
