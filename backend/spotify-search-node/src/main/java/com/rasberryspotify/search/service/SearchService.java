package com.rasberryspotify.search.service;

import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.search.SearchResponse;
import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.Track;
import com.rasberryspotify.core.map.PlaylistMapper;
import com.rasberryspotify.core.map.TrackMapper;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.TrackRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final TrackRepository trackRepository;
    private final PlaylistRepository playlistRepository;
    private final TrackMapper trackMapper;
    private final PlaylistMapper playlistMapper;

    public enum SearchType {
        ALL, TRACKS, PLAYLISTS
    }

    @Transactional(readOnly = true)
    public SearchResponse search(
            UUID currentUserId,
            String query,
            SearchType type,
            Pageable pageable
    ) {
        SearchType effectiveType = type != null ? type : SearchType.ALL;
        String cleanQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";

        Page<TrackResponse> tracks = Page.empty(pageable);
        Page<PlaylistResponse> playlists = Page.empty(pageable);

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.TRACKS) {
            tracks = trackRepository.findAll(trackSpecification(currentUserId, cleanQuery), pageable)
                    .map(trackMapper::toResponse);
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.PLAYLISTS) {
            playlists = playlistRepository.findAll(playlistSpecification(currentUserId, cleanQuery), pageable)
                    .map(playlistMapper::toResponse);
        }

        return new SearchResponse(tracks, playlists);
    }

    private Specification<Track> trackSpecification(UUID currentUserId, String q) {
        return (root, criteriaQuery, cb) -> {
            criteriaQuery.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            Predicate isPublic = cb.isTrue(root.get("isPublic"));
            Predicate isOwner = cb.equal(root.get("uploadedBy").get("id"), currentUserId);
            predicates.add(cb.or(isPublic, isOwner));

            if (!q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("lyrics")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Playlist> playlistSpecification(UUID currentUserId, String q) {
        return (root, criteriaQuery, cb) -> {
            criteriaQuery.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            Predicate isPublic = cb.equal(root.get("visibility"), "public");
            Predicate isOwner = cb.equal(root.get("owner").get("id"), currentUserId);
            predicates.add(cb.or(isPublic, isOwner));

            if (!q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}