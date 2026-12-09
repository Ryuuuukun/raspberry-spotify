package com.rasberryspotify.search.service;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.search.SearchResponse;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.entities.Genre;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.Tag;
import com.rasberryspotify.core.entities.Track;
import com.rasberryspotify.core.map.GenreMapper;
import com.rasberryspotify.core.map.PlaylistMapper;
import com.rasberryspotify.core.map.TagMapper;
import com.rasberryspotify.core.map.TrackMapper;
import com.rasberryspotify.core.repositories.GenreRepository;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.TagRepository;
import com.rasberryspotify.core.repositories.TrackRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;
    private final GenreMapper genreMapper;
    private final TagMapper tagMapper;

    public enum SearchType {
        ALL, TRACKS, PLAYLISTS, TAGS, GENRES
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
        List<TagResponse> tags = List.of();
        List<GenreResponse> genres = List.of();

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.TRACKS) {
            tracks = trackRepository.findAll(trackSpecification(currentUserId, cleanQuery), pageable)
                    .map(trackMapper::toResponse);
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.PLAYLISTS) {
            playlists = playlistRepository.findAll(playlistSpecification(currentUserId, cleanQuery), pageable)
                    .map(playlistMapper::toResponse);
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.TAGS) {
            tags = cleanQuery.isBlank()
                    ? tagRepository.findAll(PageRequest.of(0,10, Sort.by("name"))).stream().map(tagMapper::toResponse).toList()
                    : tagRepository.findAll(tagSpecification(cleanQuery)).stream().map(tagMapper::toResponse).toList();
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.GENRES) {
            genres = cleanQuery.isBlank()
                    ? genreRepository.findAll(PageRequest.of(0, 10, Sort.by("name"))).stream().map(genreMapper::toResponse).toList()
                    : genreRepository.findAll(genreSpecification(cleanQuery)).stream().map(genreMapper::toResponse).toList();
        }

        return new SearchResponse(tracks, playlists, tags, genres);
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
                        cb.like(cb.lower(root.get("lyrics")), like),
                        cb.like(cb.lower(root.join("genres", JoinType.LEFT).get("name")), like),
                        cb.like(cb.lower(root.join("tags", JoinType.LEFT).get("name")), like)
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
                        cb.like(cb.lower(root.get("description")), like),
                        cb.like(cb.lower(root.join("genres", JoinType.LEFT).get("name")), like),
                        cb.like(cb.lower(root.join("tags", JoinType.LEFT).get("name")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Tag> tagSpecification(String q) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + q.toLowerCase() + "%");
    }

    private Specification<Genre> genreSpecification(String q) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + q.toLowerCase() + "%");
    }
}