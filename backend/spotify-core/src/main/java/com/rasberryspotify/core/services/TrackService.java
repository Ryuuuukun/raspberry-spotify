package com.rasberryspotify.core.services;

import com.rasberryspotify.core.dto.track.TrackCreateRequest;
import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.dto.track.TrackUpdateRequest;
import com.rasberryspotify.core.entities.Genre;
import com.rasberryspotify.core.entities.Tag;
import com.rasberryspotify.core.entities.Track;
import com.rasberryspotify.core.entities.User;
import com.rasberryspotify.core.exception.AccessDeniedException;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.TrackMapper;
import com.rasberryspotify.core.repositories.GenreRepository;
import com.rasberryspotify.core.repositories.TagRepository;
import com.rasberryspotify.core.repositories.TrackRepository;
import com.rasberryspotify.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrackService {
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final TrackMapper trackMapper;
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;

    @Transactional
    public TrackResponse create(UUID currentUserId, TrackCreateRequest request) {
        User uploader = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Set<Genre> genres = request.getGenreIds() == null ? Set.of()
                : new HashSet<>(genreRepository.findAllById(request.getGenreIds()));
        Set<Tag> tags = request.getTagIds() == null ? Set.of()
                : new HashSet<>(tagRepository.findAllById(request.getTagIds()));

        Track track = Track.builder()
                .title(request.getTitle())
                .audioUrl(request.getFileKey())
                .coverArt(request.getCoverArt())
                .durationMs(request.getDurationMs())
                .releaseDate(request.getReleaseDate())
                .isPublic(Boolean.TRUE.equals(request.getIsPublic()))
                .lyrics(request.getLyrics())
                .uploadedBy(uploader)
                .genres(genres)
                .tags(tags)
                .build();

        return trackMapper.toResponse(trackRepository.save(track));
    }

    @Transactional(readOnly = true)
    public TrackResponse getById(UUID trackId, UUID currentUserId, boolean isAdmin) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new NotFoundException("Track not found: " + trackId));

        boolean isOwner = track.getUploadedBy() != null
                && track.getUploadedBy().getId().equals(currentUserId);

        if (!Boolean.TRUE.equals(track.getIsPublic())
                && !isOwner && !isAdmin) {
            throw new AccessDeniedException("This track is private");
        }

        return trackMapper.toResponse(track);
    }

    @Transactional
    public TrackResponse update(UUID trackId, UUID currentUserId, boolean isAdmin, TrackUpdateRequest request) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new NotFoundException("Track not found: " + trackId));

        boolean isOwner = track.getUploadedBy() != null
                && track.getUploadedBy().getId().equals(currentUserId);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Only the owner can update this track");
        }

        if (request.getGenreIds() != null) {
            track.setGenres(new HashSet<>(genreRepository.findAllById(request.getGenreIds())));
        }

        if (request.getTagIds() != null) {
            track.setTags(new HashSet<>(tagRepository.findAllById(request.getTagIds())));
        }

        trackMapper.updateTrackFromRequest(request, track);

        return trackMapper.toResponse(trackRepository.save(track));
    }


    @Transactional(readOnly = true)
    public List<TrackResponse> getMyTracks(UUID currentUserId) {
        return trackMapper.toResponses(trackRepository.findAllByUploadedById(currentUserId));
    }

    @Transactional(readOnly = true)
    public Page<TrackResponse> getMyTracks(UUID userId, Pageable pageable) {
        return this.trackRepository.findAllByUploadedById(userId, pageable)
                .map(this.trackMapper::toResponse);
    }

    @Transactional
    public void delete(UUID trackId, UUID currentUserId, boolean isAdmin) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new NotFoundException("Track not found: " + trackId));

        boolean isOwner = track.getUploadedBy() != null
                && track.getUploadedBy().getId().equals(currentUserId);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Only the owner can delete this track");
        }

        trackRepository.delete(track);
    }
}
