package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.entities.Genre;
import com.rasberryspotify.core.repositories.GenreRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.rasberryspotify.core.exception.ConflictException;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenreController {
    private final GenreRepository genreRepository;

    @GetMapping
    public List<GenreResponse> list() {
        return genreRepository.findAll().stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<GenreResponse> create(@RequestBody @Valid GenreCreateRequest req) {
        if (genreRepository.findByNameIgnoreCase(req.name()).isPresent()) {
            throw new ConflictException("Genre already exists");
        }
        var saved = genreRepository.save(Genre.builder().name(req.name()).build());

        return ResponseEntity.status(HttpStatus.CREATED).body(new GenreResponse(saved.getId(), saved.getName()));
    }

    public record GenreCreateRequest(
            @NotBlank
            @Size(max = 255)
            String name
    ) {}
}
