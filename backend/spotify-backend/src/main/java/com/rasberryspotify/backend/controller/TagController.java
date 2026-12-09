package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.entities.Tag;
import com.rasberryspotify.core.repositories.GenreRepository;
import com.rasberryspotify.core.repositories.TagRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.rasberryspotify.core.exception.ConflictException;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagRepository tagRepository;

    @GetMapping
    public List<TagResponse> list() {
        return tagRepository.findAll().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<TagResponse> create(@RequestBody @Valid TagCreateRequest req) {
        if (tagRepository.findByNameIgnoreCase(req.name()).isPresent()) {
            throw new ConflictException("Tag already exists");
        }
        var saved = tagRepository.save(Tag.builder().name(req.name()).build());

        return ResponseEntity.status(HttpStatus.CREATED).body(new TagResponse(saved.getId(), saved.getName()));
    }

    public record TagCreateRequest(
            @NotBlank
            @Size(max = 255)
            String name
    ) {}
}
