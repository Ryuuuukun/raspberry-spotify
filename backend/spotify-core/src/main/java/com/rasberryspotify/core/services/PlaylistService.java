package com.rasberryspotify.core.services;

import com.rasberryspotify.core.dto.playlist.PlaylistCreateRequest;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistUpdateRequest;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.exception.AccessDeniedException;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.PlaylistMapper;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.realtime.DeliveryEvent;
import com.rasberryspotify.core.realtime.DeliveryEventPublisher;
import com.rasberryspotify.core.realtime.DeliveryEventTarget;
import com.rasberryspotify.core.repositories.GenreRepository;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.TagRepository;
import com.rasberryspotify.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaylistService {
    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;

    private final DeliveryEventPublisher eventPublisher;

    private final PlaylistMapper playlistMapper;

    @Transactional
    public PlaylistResponse create(UUID ownerId, PlaylistCreateRequest request) {
        var owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new NotFoundException("User was not found."));
        var playlist = Playlist.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .visibility(request.getVisibility() != null ? request.getVisibility() : "public")
                .owner(owner)
                .genres(request.getGenreIds() == null ? Set.of()
                        : new HashSet<>(genreRepository.findAllById(request.getGenreIds())))
                .tags(request.getTagIds() == null ? Set.of()
                        : new HashSet<>(tagRepository.findAllById(request.getTagIds())))
                .build();

        var saved = playlistRepository.save(playlist);
        eventPublisher.publish(
                DeliveryEventTarget.user(
                        owner.getKeycloakId().toString(),
                        "/queue/library"
                ),
                DeliveryEvent.builder()
                        .type(DeliveryEvent.Type.LIBRARY_UPDATE).build()
        );

        return playlistMapper.toResponse(saved);
    }

    @Transactional
    public PlaylistResponse update(UUID playlistId, UUID currentUserId, boolean isAdmin, PlaylistUpdateRequest request) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));

        boolean isOwner = playlist.getOwner().getId().equals(currentUserId);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Only the owner can update this playlist");
        }

        if (request.getGenreIds() != null) {
            playlist.setGenres(new HashSet<>(genreRepository.findAllById(request.getGenreIds())));
        }
        if (request.getTagIds() != null) {
            playlist.setTags(new HashSet<>(tagRepository.findAllById(request.getTagIds())));
        }

        playlistMapper.updatePlaylistFromRequest(request, playlist);
        var saved = playlistRepository.save(playlist);

        eventPublisher.publish(
                DeliveryEventTarget.user(
                        saved.getOwner().getKeycloakId().toString(),
                        "/queue/library"
                ),
                DeliveryEvent.builder()
                        .type(DeliveryEvent.Type.LIBRARY_UPDATE).build()
        );

        return playlistMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID playlistId, UUID currentUserId, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(playlistId)
                        .orElseThrow(() -> new NotFoundException("Playlist was not found."));

        boolean isOwner = playlist.getOwner().getId().equals(currentUserId);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Only the owner can delete this playlist");
        }

        playlistRepository.delete(playlist);
        eventPublisher.publish(
                DeliveryEventTarget.user(
                        playlist.getOwner().getKeycloakId().toString(),
                        "/queue/library"
                ),
                DeliveryEvent.builder()
                        .type(DeliveryEvent.Type.LIBRARY_UPDATE).build()
        );
    }

    @Transactional(readOnly = true)
    public PlaylistResponse getById(UUID playlistId, UUID currentUserId, boolean isAdmin) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));

        boolean isOwner = playlist.getOwner().getId().equals(currentUserId);
        boolean isPublic = "public".equals(playlist.getVisibility());

        if (!isPublic && !isOwner && !isAdmin) {
            throw new AccessDeniedException("This playlist is private.");
        }

        return playlistMapper.toResponse(playlist);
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
    public Page<PlaylistResponse> getAll(Pageable pageable, UUID currentUserId, boolean isAdmin) {
        if (isAdmin) {
            return playlistRepository.findAll(pageable)
                    .map(playlistMapper::toResponse);
        }

        Specification<Playlist> spec = (root, query, cb) -> cb.or(
                cb.equal(root.get("visibility"), "public"),
                cb.equal(root.get("owner").get("id"), currentUserId)
        );

        return playlistRepository.findAll(spec, pageable)
                .map(playlistMapper::toResponse);
    }
}
