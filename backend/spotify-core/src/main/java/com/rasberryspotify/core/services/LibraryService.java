package com.rasberryspotify.core.services;

import com.rasberryspotify.core.dto.library.LibraryPlaylistResponse;
import com.rasberryspotify.core.dto.library.LibraryResponse;
import com.rasberryspotify.core.entities.Library;
import com.rasberryspotify.core.entities.LibraryPlaylist;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.User;
import com.rasberryspotify.core.exception.AccessDeniedException;
import com.rasberryspotify.core.exception.ConflictException;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.LibraryPlaylistMapper;
import com.rasberryspotify.core.realtime.DeliveryEvent;
import com.rasberryspotify.core.realtime.DeliveryEventPublisher;
import com.rasberryspotify.core.realtime.DeliveryEventTarget;
import com.rasberryspotify.core.repositories.LibraryPlaylistRepository;
import com.rasberryspotify.core.repositories.LibraryRepository;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LibraryService {
    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final LibraryRepository libraryRepository;
    private final LibraryPlaylistRepository libraryPlaylistRepository;
    private final LibraryPlaylistMapper libraryPlaylistMapper;
    private final DeliveryEventPublisher eventPublisher;

    @Transactional
    public LibraryResponse getLibrary(UUID currentUserId, Pageable pageable) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found: " + currentUserId));

        Library library = getOrCreateLibrary(user);

        Page<LibraryPlaylistResponse> page = libraryPlaylistRepository
                .findAllByLibraryId(library.getId(), pageable)
                .map(lp -> libraryPlaylistMapper.toResponse(lp, currentUserId));

        return new LibraryResponse(library.getId(), user.getId(), library.getCreatedAt(), page);
    }

    @Transactional
    public void addOwnedPlaylist(User owner, Playlist playlist) {
        Library library = getOrCreateLibrary(owner);

        if (!libraryPlaylistRepository.existsByLibraryIdAndPlaylistId(library.getId(), playlist.getId())) {
            libraryPlaylistRepository.save(LibraryPlaylist.builder()
                    .library(library)
                    .playlist(playlist)
                    .build());
        }
    }

    @Transactional
    public LibraryPlaylistResponse addPlaylist(UUID currentUserId, UUID playlistId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found: " + currentUserId));

        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist not found: " + playlistId));

        boolean isOwner = playlist.getOwner().getId().equals(currentUserId);
        if (!isOwner && "private".equals(playlist.getVisibility())) {
            throw new AccessDeniedException("Cannot add private playlist of another user");
        }

        Library library = getOrCreateLibrary(user);

        if (libraryPlaylistRepository.existsByLibraryIdAndPlaylistId(library.getId(), playlist.getId())) {
            throw new ConflictException("Playlist already in library");
        }

        LibraryPlaylist entry = libraryPlaylistRepository.save(LibraryPlaylist.builder()
                .library(library)
                .playlist(playlist)
                .build());

        publishLibraryUpdate(user);
        return libraryPlaylistMapper.toResponse(entry, currentUserId);
    }

    @Transactional
    public void removePlaylist(UUID currentUserId, UUID playlistId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found: " + currentUserId));

        Library library = getOrCreateLibrary(user);

        LibraryPlaylist entry = libraryPlaylistRepository
                .findByLibraryIdAndPlaylistId(library.getId(), playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist not found in library: " + playlistId));

        if (entry.getPlaylist().getOwner().getId().equals(currentUserId)) {
            throw new ConflictException("Owned playlists cannot be removed from library; delete the playlist instead");
        }

        libraryPlaylistRepository.delete(entry);
        publishLibraryUpdate(user);
    }

    private Library getOrCreateLibrary(User user) {
        return libraryRepository.findByUserId(user.getId())
                .orElseGet(() -> createLibraryWithOwnedPlaylists(user));
    }

    private Library createLibraryWithOwnedPlaylists(User user) {
        Library library = libraryRepository.save(Library.builder()
                .user(user)
                .build());

        List<Playlist> owned = playlistRepository.findAllByOwnerId(user.getId());
        if (!owned.isEmpty()) {
            List<LibraryPlaylist> entries = owned.stream()
                    .map(p -> LibraryPlaylist.builder()
                            .library(library)
                            .playlist(p)
                            .build())
                    .toList();
            libraryPlaylistRepository.saveAll(entries);
        }

        if (library.getCreatedAt() == null) {
            library.setCreatedAt(OffsetDateTime.now());
        }
        return library;
    }

    private void publishLibraryUpdate(User user) {
        eventPublisher.publish(
                DeliveryEventTarget.user(
                        user.getKeycloakId().toString(),
                        "/queue/library"
                ),
                DeliveryEvent.builder()
                        .type(DeliveryEvent.Type.LIBRARY_UPDATE)
                        .build()
        );
    }
}