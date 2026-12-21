package com.rasberryspotify.backend.services;

import com.rasberryspotify.core.dto.library.LibraryItemResponse;
import com.rasberryspotify.core.entities.LibraryItem;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.User;
import com.rasberryspotify.core.exception.AccessDeniedException;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.LibraryItemMapper;
import com.rasberryspotify.core.realtime.DeliveryEvent;
import com.rasberryspotify.core.realtime.DeliveryEventPublisher;
import com.rasberryspotify.core.realtime.DeliveryEventTarget;
import com.rasberryspotify.core.repositories.LibraryItemRepository;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LibraryService {
    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final LibraryItemRepository libraryItemRepository;

    private final LibraryItemMapper libraryItemMapper;

    private final DeliveryEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public Page<LibraryItemResponse> getLibrary(UUID userId, Pageable pageable) {
        return getLibrary(userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found.")), pageable);
    }

    @Transactional(readOnly = true)
    public Page<LibraryItemResponse> getLibrary(User user, Pageable pageable) {
        return libraryItemRepository.findAllByUserId(user.getId(), pageable)
                .map(libraryItemMapper::toResponse);
    }

    @Transactional
    public void addPlaylist(UUID userId, UUID playlistId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found."));
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist was not found."));
    }

    @Transactional
    public void addPlaylist(User user, Playlist playlist) {
        if (!libraryItemRepository.existsByUserIdAndPlaylistId(user.getId(), playlist.getId())) {
            libraryItemRepository.save(LibraryItem.builder()
                    .user(user)
                    .playlist(playlist)
                    .type(LibraryItem.Type.PLAYLIST)
                    .addedAt(OffsetDateTime.now())
                    .build());
            publishLibraryUpdate(user);
        }
    }

    @Transactional
    public void addArtist(UUID userId, UUID artistId, Pageable pageable) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found."));
        var artist = userRepository.findById(artistId)
                .orElseThrow(() -> new NotFoundException("Artist was not found."));
    }

    @Transactional
    public void addArtist(User user, User artist, Pageable pageable) {
        if (!libraryItemRepository.existsByUserIdAndArtistId(user.getId(), artist.getId())) {
            libraryItemRepository.save(LibraryItem.builder()
                    .user(user)
                    .artist(artist)
                    .type(LibraryItem.Type.ARTIST)
                    .addedAt(OffsetDateTime.now())
                    .build());
            publishLibraryUpdate(user);
        }
    }

    @Transactional
    public void pinItem(UUID userId, UUID itemId, Boolean pin) {
        pinItem(userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found.")), itemId, pin);
    }

    @Transactional
    public void pinItem(User user, UUID itemId, Boolean pin) {
        var item = libraryItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item was not found."));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("The library does not belong to the user.");
        }

        item.setPined(pin);

        libraryItemRepository.save(item);
        publishLibraryUpdate(user);
    }

    @Transactional
    public void deleteItem(UUID userId, UUID itemId) {
        deleteItem(userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found.")), itemId);
    }

    @Transactional
    public void deleteItem(User user, UUID itemId) {
        var item = libraryItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item was not found."));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("The library does not belong to the user.");
        }

        libraryItemRepository.delete(item);
        publishLibraryUpdate(user);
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