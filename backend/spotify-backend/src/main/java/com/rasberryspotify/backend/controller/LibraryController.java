package com.rasberryspotify.backend.controller;

import com.rasberryspotify.core.dto.library.LibraryItemResponse;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.backend.services.LibraryService;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<Void> addArtist(
            @PathVariable UUID artistId,
            @PageableDefault(size = 30, sort = "addedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        libraryService.addArtist(userProvider.getCurrentUserId(), artistId, pageable);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/playlist/{playlistId}")
    public ResponseEntity<Page<LibraryItemResponse>> addPlaylist(
            @PathVariable UUID playlistId,
            @PageableDefault(size = 30, sort = "addedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        libraryService.addArtist(userProvider.getCurrentUserId(), playlistId, pageable);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pined/{itemId}")
    public ResponseEntity<Void> pinItem(@PathVariable UUID itemId, @RequestParam Boolean value) {
        libraryService.pinItem(userProvider.getCurrentUser(), itemId, value);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID itemId) {
        libraryService.deleteItem(userProvider.getCurrentUser(), itemId);
        return ResponseEntity.noContent().build();
    }
}