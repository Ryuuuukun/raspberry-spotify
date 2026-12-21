package com.rasberryspotify.backend.services;

import com.rasberryspotify.backend.storage.CoverStorageService;
import com.rasberryspotify.core.dto.user.UserResponse;
import com.rasberryspotify.core.dto.user.UserUpdateRequest;
import com.rasberryspotify.core.entities.User;
import com.rasberryspotify.core.exception.NotFoundException;
import com.rasberryspotify.core.map.UserMapper;
import com.rasberryspotify.core.provider.CurrentUserProvider;
import com.rasberryspotify.core.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    private final CurrentUserProvider userProvider;

    private final CoverStorageService coverStorageService;

    @Transactional
    public UserResponse update(UUID userId, UserUpdateRequest request) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User was not found."));

        return this.update(user, request);
    }

    @Transactional
    public UserResponse update(User user, UserUpdateRequest request) {
        userMapper.updateFromRequest(user, request);
        user.setUpdatedAt(OffsetDateTime.now());

        if (Boolean.TRUE.equals(request.getDeleteAvatar())) {
            coverStorageService.delete(user.getAvatarKey());
            user.setAvatarKey(null);
            user.setAvatarUrl(null);
        }

        if (request.getAvatarKey() != null) {
            coverStorageService.delete(user.getAvatarKey());
            user.setAvatarKey(request.getAvatarKey());
            user.setAvatarUrl(coverStorageService.getPublicURL(request.getAvatarKey())
                    .toString());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse getById(UUID userId) {
        return userRepository.findById(userId)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("User was not found."));
    }

    @Transactional
    public UserResponse getMe() {
        return userMapper.toResponse(userProvider.getCurrentUser());
    }
}
