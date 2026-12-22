package com.rasberryspotify.backend.services;

import com.rasberryspotify.core.realtime.DeliveryEvent;
import com.rasberryspotify.core.realtime.DeliveryEventPublisher;
import com.rasberryspotify.core.realtime.DeliveryEventTarget;
import com.rasberryspotify.core.repositories.LibraryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaylistNotificationService {
    private final DeliveryEventPublisher publisher;

    private final LibraryItemRepository libraryItemRepository;

    public void publishPlaylistUpdate(UUID ownerKeycloakId, UUID playlistId) {
        publisher.publish(
                DeliveryEventTarget.topic("/queue/playlist/%s".formatted(playlistId)),
                DeliveryEvent.type(DeliveryEvent.Type.PLAYLIST_UPDATE)
        );
        publishLibraryUpdate(ownerKeycloakId, playlistId);
    }

    public void publishPlaylistTracksUpdate(UUID playlistId) {
        publisher.publish(
                DeliveryEventTarget.topic("/queue/playlist/%s".formatted(playlistId)),
                DeliveryEvent.type(DeliveryEvent.Type.PLAYLIST_UPDATE)
        );
    }

    public void publishPlaylistDelete(UUID ownerKeycloakId, UUID playlistId) {
        publisher.publish(
                DeliveryEventTarget.topic("/queue/playlist/%s".formatted(playlistId)),
                DeliveryEvent.type(DeliveryEvent.Type.PLAYLIST_DELETE)
        );
        publishLibraryUpdate(ownerKeycloakId, playlistId);
    }

    @Transactional(readOnly = true)
    protected void publishLibraryUpdate(UUID ownerKeycloakId, UUID playlistId) {
        publisher.publish(
                DeliveryEventTarget.user(ownerKeycloakId.toString(), "/queue/library"),
                DeliveryEvent.type(DeliveryEvent.Type.LIBRARY_UPDATE)
        );
        libraryItemRepository.findAllByPlaylistId(playlistId)
                .parallelStream().forEach(item ->
                        publisher.publish(
                            DeliveryEventTarget.user(item.getUser().getKeycloakId().toString(), "/queue/library"),
                            DeliveryEvent.type(DeliveryEvent.Type.LIBRARY_UPDATE)
                        ));
    }
}
