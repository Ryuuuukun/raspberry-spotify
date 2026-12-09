package com.rasberryspotify.core.repositories;

import com.rasberryspotify.core.entities.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface GenreRepository extends JpaRepository<Genre, UUID>, JpaSpecificationExecutor<Genre> {
    Optional<Genre> findByNameIgnoreCase(String name);
}
