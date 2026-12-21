package com.rasberryspotify.core.repositories;

import com.rasberryspotify.core.entities.LibraryPlaylist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LibraryPlaylistRepository extends JpaRepository<LibraryPlaylist, UUID> {

    Page<LibraryPlaylist> findAllByLibraryId(UUID libraryId, Pageable pageable);

    Optional<LibraryPlaylist> findByLibraryIdAndPlaylistId(UUID libraryId, UUID playlistId);

    boolean existsByLibraryIdAndPlaylistId(UUID libraryId, UUID playlistId);
}