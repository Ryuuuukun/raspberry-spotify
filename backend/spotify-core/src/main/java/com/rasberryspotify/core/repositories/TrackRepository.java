package com.rasberryspotify.core.repositories;

import com.rasberryspotify.core.entities.Track;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TrackRepository extends JpaRepository<Track, UUID>, JpaSpecificationExecutor<Track> {

    List<Track> findAllByUploadedById(UUID uploadedById);
    Page<Track> findAllByUploadedById(UUID uploadedById, Pageable pageable);

    List<Track> findAllByIsPublicTrue();
}