package com.rasberryspotify.core.dto.user;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private UUID id;

    private UUID keycloakId;

    private String username;
    private String displayName;

    private String bio;

    private String avatarUrl;
    private String avatarKey;

    private Boolean isPrivate;
    private Boolean isActive;

    private Boolean isActive;
    
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
