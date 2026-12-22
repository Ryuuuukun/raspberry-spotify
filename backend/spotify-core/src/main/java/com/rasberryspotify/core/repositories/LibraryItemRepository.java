package com.rasberryspotify.core.repositories;

import com.rasberryspotify.core.entities.LibraryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LibraryItemRepository extends JpaRepository<LibraryItem, UUID> {
    Page<LibraryItem> findAllByUserId(UUID userId, Pageable pageable);

    List<LibraryItem> findAllByPlaylistId(UUID playlistId);

    Optional<LibraryItem> findByUserIdAndArtistId(UUID userId, UUID artistId);
    Optional<LibraryItem> findByUserIdAndPlaylistId(UUID userId, UUID playlistId);

    boolean existsByUserIdAndPlaylistId(UUID userId, UUID playlistId);
    boolean existsByUserIdAndArtistId(UUID userId, UUID artistId);

    void deleteByUserIdAndArtistId(UUID userId, UUID artistId);
    void deleteByUserIdAndPlaylistId(UUID userId, UUID playlistId);
}