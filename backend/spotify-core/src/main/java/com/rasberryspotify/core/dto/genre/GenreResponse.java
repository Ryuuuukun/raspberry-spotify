package com.rasberryspotify.core.dto.genre;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenreResponse {
    private UUID id;
    private String name;
}
