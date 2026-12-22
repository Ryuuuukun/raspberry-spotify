package com.rasberryspotify.core.dto.search;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.dto.track.TrackResponse;
import org.springframework.data.domain.Page;
import com.rasberryspotify.core.dto.user.UserResponse;

import java.util.List;

public record SearchResponse(
        Page<TrackResponse> tracks,
        Page<PlaylistResponse> playlists,
        List<TagResponse> tags,
        List<GenreResponse> genres,
        Page<UserResponse> users
) {}