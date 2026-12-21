package com.rasberryspotify.core.dto.library;

import com.rasberryspotify.core.entities.LibraryItem;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LibraryItemResponse {
    private Object object;

    private Boolean pined;
    private LibraryItem.Type type;

    private OffsetDateTime addedAt;
}
