package com.rasberryspotify.core.dto.user;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    private String displayName;
    private String bio;

    private String  avatarKey;

    private Boolean isPrivate;
    private Boolean isActive;

    @Builder.Default
    private Boolean deleteAvatar = false;
}
