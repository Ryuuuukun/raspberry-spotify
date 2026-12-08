package com.rasberryspotify.core.dto.search;

import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.track.TrackResponse;
import org.springframework.data.domain.Page;

public record SearchResponse(
        Page<TrackResponse> tracks,
        Page<PlaylistResponse> playlists

        // TODO [жанры/теги]: когда коллега добавит GenreResponse и TagResponse,
        // можно добавить сюда List<TagResponse> tags и List<GenreResponse> genres
) {}