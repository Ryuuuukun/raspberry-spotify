package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.playlist.PlaylistTracksUpdateRequest;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.dto.playlist.PlaylistCreateRequest;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistUpdateRequest;
import com.rasberryspotify.backend.services.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {
    private final CurrentUserProvider userProvider;
    private final PlaylistService playlistService;

    @PostMapping
    public ResponseEntity<PlaylistResponse> create(
            @Valid @RequestBody PlaylistCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(playlistService.create(userProvider.getCurrentUserId(), request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PlaylistResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody PlaylistUpdateRequest request) {

        return ResponseEntity.ok(playlistService.update(id, userProvider.getCurrentUserId(), userProvider.isAdmin(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id) {

        playlistService.delete(id, userProvider.getCurrentUserId(), userProvider.isAdmin());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/items/{id}")
    public ResponseEntity<PlaylistResponse> addItems(@PathVariable UUID id, @RequestBody PlaylistTracksUpdateRequest request) {
        return ResponseEntity.ok(playlistService
                .addTracks(id, userProvider.getCurrentUserId(), request));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<PlaylistResponse> deleteItems(@PathVariable UUID id, @RequestBody PlaylistTracksUpdateRequest request) {
        return ResponseEntity.ok(playlistService
                .removeTracks(id, userProvider.getCurrentUserId(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(playlistService.getById(id, userProvider.getCurrentUserId(), userProvider.isAdmin()));
    }

    @GetMapping("/owner")
    public ResponseEntity<Page<PlaylistResponse>> getByOwner(Pageable pageable) {
        return ResponseEntity.ok(playlistService.getByOwner(userProvider.getCurrentUserId(), pageable));
    }

    @GetMapping
    public ResponseEntity<Page<PlaylistResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(playlistService.getAll(pageable, userProvider.getCurrentUserId(), userProvider.isAdmin()));
    }
}