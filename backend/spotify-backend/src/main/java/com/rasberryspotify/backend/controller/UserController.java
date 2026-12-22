package com.rasberryspotify.backend.controller;

import com.rasberryspotify.backend.services.UserService;
import com.rasberryspotify.core.dto.user.UserUpdateRequest;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final CurrentUserProvider userProvider;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe() {
        return ResponseEntity.ok(userService.getMe());
    }

    @PostMapping("/me")
    public ResponseEntity<UserResponse> update(@RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService
                .update(userProvider.getCurrentUser(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(userService.getAll(pageable));
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> block(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.setActive(id,false));
    }

    @PatchMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> unblock(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.setActive(id, true));
    }

}