package com.rasberryspotify.core.repositories;

import com.rasberryspotify.core.entities.LibraryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LibraryItemRepository extends JpaRepository<LibraryItem, UUID> {
    Page<LibraryItem> findAllByUserId(UUID userId, Pageable pageable);

    boolean existsByUserIdAndPlaylistId(UUID userId, UUID playlistId);
    boolean existsByUserIdAndArtistId(UUID userId, UUID artistId);
}