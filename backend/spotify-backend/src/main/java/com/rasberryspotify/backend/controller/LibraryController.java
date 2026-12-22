package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.library.LibraryItemResponse;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.backend.services.LibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    public ResponseEntity<Page<LibraryItemResponse>> getLibrary(
            @PageableDefault(size = 30, sort = "addedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(libraryService
                .getLibrary(userProvider.getCurrentUser(), pageable));
    }

    @PostMapping("/artist/{artistId}")
    public ResponseEntity<Void> addArtist(@PathVariable UUID artistId) {
        libraryService.addArtist(userProvider.getCurrentUserId(), artistId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/playlist/{playlistId}")
    public ResponseEntity<Page<LibraryItemResponse>> addPlaylist(@PathVariable UUID playlistId) {
        libraryService.addPlaylist(userProvider.getCurrentUserId(), playlistId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pined/{itemId}")
    public ResponseEntity<Void> pinItem(@PathVariable UUID itemId, @RequestParam Boolean value) {
        libraryService.pinItem(userProvider.getCurrentUser(), itemId, value);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{objectId}")
    public ResponseEntity<Boolean> hasItem(@PathVariable UUID objectId) {
        var currentId = userProvider.getCurrentUserId();

        return ResponseEntity.ok(libraryService.hasArtist(currentId, objectId) ||
                libraryService.hasPlaylist(currentId, objectId));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID itemId) {
        libraryService.deleteItem(userProvider.getCurrentUser(), itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/artist/{artistId}")
    public ResponseEntity<Void> deleteArtist(@PathVariable UUID artistId) {
        libraryService.deleteItemByArtist(userProvider.getCurrentUser(), artistId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/playlist/{playlistId}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable UUID playlistId) {
        libraryService.deleteItemByPlaylist(userProvider.getCurrentUser(), playlistId);
        return ResponseEntity.noContent().build();
    }
}