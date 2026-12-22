package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.library.LibraryPlaylistResponse;
import com.rasberryspotify.core.dto.library.LibraryResponse;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.services.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
public class LibraryController {
    private final LibraryService libraryService;
    private final CurrentUserProvider userProvider;

    @GetMapping
    public ResponseEntity<LibraryResponse> getLibrary(
            @PageableDefault(size = 20, sort = "addedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                libraryService.getLibrary(userProvider.getCurrentUserId(), pageable)
        );
    }

    @PostMapping("/playlists/{playlistId}")
    public ResponseEntity<LibraryPlaylistResponse> addPlaylist(@PathVariable UUID playlistId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libraryService.addPlaylist(userProvider.getCurrentUserId(), playlistId));
    }

    @DeleteMapping("/playlists/{playlistId}")
    public ResponseEntity<Void> removePlaylist(@PathVariable UUID playlistId) {
        libraryService.removePlaylist(userProvider.getCurrentUserId(), playlistId);
        return ResponseEntity.noContent().build();
    }
}