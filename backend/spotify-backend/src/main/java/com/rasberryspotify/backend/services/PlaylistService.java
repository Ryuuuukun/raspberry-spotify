package com.rasberryspotify.backend.services;

import com.rasberryspotify.backend.storage.CoverStorageService;
import com.rasberryspotify.core.dto.playlist.PlaylistCreateRequest;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistTracksUpdateRequest;
import com.rasberryspotify.core.dto.playlist.PlaylistUpdateRequest;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.PlaylistTrack;
import com.rasberryspotify.core.exception.AccessDeniedException;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.PlaylistMapper;
import com.rasberryspotify.core.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final GenreRepository genreRepository;
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    private final PlaylistNotificationService notificationService;

    private final LibraryService libraryService;

   private final PlaylistMapper playlistMapper;

    private final CoverStorageService coverStorageService;

    @Transactional
    public PlaylistResponse create(UUID ownerId, PlaylistCreateRequest request) {
        var owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new NotFoundException("User was not found."));

        var playlist = Playlist.builder()
                .title(request.getTitle())
                .coverKey(request.getCoverKey())
                .coverUrl(request.getCoverKey() != null ?
                        coverStorageService.getPublicURL(request.getCoverKey()).toString() : null)
                .description(request.getDescription())
                .visibility(request.getVisibility() != null ? request.getVisibility() : "public")
                .owner(owner)
                .genres(request.getGenreIds() == null ? Set.of()
                        : new HashSet<>(genreRepository.findAllById(request.getGenreIds())))
                .tags(request.getTagIds() == null ? Set.of()
                        : new HashSet<>(tagRepository.findAllById(request.getTagIds())))
                .build();

        var saved = playlistRepository.save(playlist);
        libraryService.addPlaylist(owner.getId(), saved.getId());

        return playlistMapper.toResponse(saved);
    }

    @Transactional
    public PlaylistResponse update(UUID playlistId, UUID userId, PlaylistUpdateRequest request) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));

        if (!playlist.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("Only the owner can update this playlist");
        }

        if (request.getGenreIds() != null) {
            playlist.setGenres(new HashSet<>(genreRepository.findAllById(request.getGenreIds())));
        }

        if (request.getTagIds() != null) {
            playlist.setTags(new HashSet<>(tagRepository.findAllById(request.getTagIds())));
        }

        playlistMapper.updatePlaylistFromRequest(request, playlist);

        if (request.getCoverKey() != null) {
            coverStorageService.delete(playlist.getCoverKey());
            playlist.setCoverKey(request.getCoverKey());
            playlist.setCoverUrl(coverStorageService.getPublicURL(request.getCoverKey()).toString());
        }

        var saved = playlistRepository.save(playlist);
        notificationService.publishPlaylistUpdate(playlist.getOwner().getKeycloakId(), playlist.getId());

        return playlistMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID playlistId, UUID currentUserId) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));

        if (!playlist.getOwner().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the owner can delete this playlist");
        }

        playlistRepository.delete(playlist);
        coverStorageService.delete(playlist.getCoverKey());
        notificationService.publishPlaylistDelete(playlist.getOwner().getKeycloakId(), playlist.getId());
    }

    @Transactional
    public PlaylistResponse addTracks(UUID playlistId, UUID userId, PlaylistTracksUpdateRequest request) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found."));

        if (!playlist.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Only the owner can delete this playlist");
        }

        var tracks = playlist.getTracks();
        request.getTracks().forEach(id -> {
            trackRepository.findById(id)
                    .ifPresent(track -> {
                        tracks.add(
                                PlaylistTrack.builder()
                                        .playlist(playlist)
                                        .track(track)
                                        .position(tracks.size() + 1)
                                        .addedBy(user)
                                        .addedAt(OffsetDateTime.now())
                                        .build()
                        );
                    });
        });
        playlist.setTracks(tracks);

        var saved = playlistRepository.save(playlist);
        notificationService.publishPlaylistTracksUpdate(playlistId);

        return playlistMapper.toResponse(saved);
    }

    @Transactional
    public PlaylistResponse removeTracks(UUID playlistId, UUID userId, PlaylistTracksUpdateRequest request) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found."));

        if (!playlist.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Only the owner can delete this playlist");
        }

        var tracks = playlist.getTracks();
        request.getTracks().forEach(id -> {
            tracks.removeIf(track -> track.getTrack().getId().equals(id));
        });
        playlist.setTracks(tracks);

        var saved = playlistRepository.save(playlist);
        notificationService.publishPlaylistTracksUpdate(playlistId);

        return playlistMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PlaylistResponse getById(UUID playlistId) {
        return playlistRepository.findById(playlistId)
                .map(playlistMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Playlist was not found"));
    }

    @Transactional(readOnly = true)
    public List<PlaylistResponse> getByOwner(UUID ownerId) {
        return playlistMapper.toResponses(playlistRepository.findAllByOwnerId(ownerId));
    }

    @Transactional(readOnly = true)
    public Page<PlaylistResponse> getByOwner(UUID ownerId, Pageable pageable) {
        return playlistRepository.findAllByOwnerId(ownerId, pageable)
                .map(playlistMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PlaylistResponse> getAll(Pageable pageable) {
        return playlistRepository.findAll(pageable)
                .map(playlistMapper::toResponse);
    }
}