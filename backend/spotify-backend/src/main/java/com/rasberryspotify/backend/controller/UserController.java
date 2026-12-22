package com.rasberryspotify.backend.controller;

import com.rasberryspotify.backend.services.UserService;
import com.rasberryspotify.core.dto.user.UserUpdateRequest;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.dto.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
}