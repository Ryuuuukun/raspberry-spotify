package com.rasberryspotify.search.service;

import com.rasberryspotify.core.dto.genre.GenreResponse;
import com.rasberryspotify.core.dto.playlist.PlaylistResponse;
import com.rasberryspotify.core.dto.search.SearchResponse;
import com.rasberryspotify.core.dto.search.SearchScope;
import com.rasberryspotify.core.dto.search.SearchType;
import com.rasberryspotify.core.dto.tag.TagResponse;
import com.rasberryspotify.core.dto.track.TrackResponse;
import com.rasberryspotify.core.dto.user.UserResponse;
import com.rasberryspotify.core.entities.Genre;
import com.rasberryspotify.core.entities.Playlist;
import com.rasberryspotify.core.entities.Tag;
import com.rasberryspotify.core.entities.Track;
import com.rasberryspotify.core.entities.User;
import com.rasberryspotify.core.map.GenreMapper;
import com.rasberryspotify.core.map.PlaylistMapper;
import com.rasberryspotify.core.map.TagMapper;
import com.rasberryspotify.core.map.TrackMapper;
import com.rasberryspotify.core.map.UserMapper;
import com.rasberryspotify.core.repositories.GenreRepository;
import com.rasberryspotify.core.repositories.PlaylistRepository;
import com.rasberryspotify.core.repositories.TagRepository;
import com.rasberryspotify.core.repositories.TrackRepository;
import com.rasberryspotify.core.repositories.UserRepository;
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
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    private final TrackMapper trackMapper;
    private final PlaylistMapper playlistMapper;
    private final GenreMapper genreMapper;
    private final TagMapper tagMapper;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public SearchResponse search(
            UUID currentUserId,
            boolean isAdmin,
            String query,
            SearchType type,
            SearchScope scope,
            Pageable pageable
    ) {
        SearchType effectiveType = type != null ? type : SearchType.ALL;
        SearchScope effectiveScope = scope != null ? scope : SearchScope.ALL;
        String cleanQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";

        Page<TrackResponse> tracks = Page.empty(pageable);
        Page<PlaylistResponse> playlists = Page.empty(pageable);
        List<TagResponse> tags = List.of();
        List<GenreResponse> genres = List.of();
        Page<UserResponse> users = Page.empty(pageable);

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.TRACKS) {
            tracks = trackRepository
                    .findAll(trackSpecification(currentUserId, isAdmin, cleanQuery, effectiveScope), pageable)
                    .map(trackMapper::toResponse);
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.PLAYLISTS) {
            playlists = playlistRepository
                    .findAll(playlistSpecification(currentUserId, isAdmin, cleanQuery, effectiveScope), pageable)
                    .map(playlistMapper::toResponse);
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.TAGS) {
            Specification<Tag> spec = tagSpecification(cleanQuery, currentUserId, effectiveScope);
            tags = cleanQuery.isBlank()
                    ? tagRepository.findAll(spec, PageRequest.of(0, 10, Sort.by("name")))
                    .stream().map(tagMapper::toResponse).toList()
                    : tagRepository.findAll(spec)
                    .stream().map(tagMapper::toResponse).toList();
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.GENRES) {
            Specification<Genre> spec = genreSpecification(cleanQuery, currentUserId, effectiveScope);
            genres = cleanQuery.isBlank()
                    ? genreRepository.findAll(spec, PageRequest.of(0, 10, Sort.by("name")))
                    .stream().map(genreMapper::toResponse).toList()
                    : genreRepository.findAll(spec)
                    .stream().map(genreMapper::toResponse).toList();
        }

        if (effectiveType == SearchType.ALL || effectiveType == SearchType.USERS) {
            users = userRepository
                    .findAll(userSpecification(currentUserId, cleanQuery, effectiveScope), pageable)
                    .map(userMapper::toResponse);
        }

        return new SearchResponse(tracks, playlists, tags, genres, users);
    }

    private Specification<Track> trackSpecification(UUID currentUserId, boolean isAdmin, String q, SearchScope scope) {
        return (root, criteriaQuery, cb) -> {
            criteriaQuery.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            if (scope == SearchScope.OWN) {
                predicates.add(cb.equal(root.get("uploadedBy").get("id"), currentUserId));
            } else if (!isAdmin) {
                Predicate isPublic = cb.isTrue(root.get("isPublic"));
                Predicate isOwner = cb.equal(root.get("uploadedBy").get("id"), currentUserId);
                predicates.add(cb.or(isPublic, isOwner));
            }

            if (!q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("lyrics"), "")), like),
                        cb.like(cb.lower(root.join("genres", JoinType.LEFT).get("name")), like),
                        cb.like(cb.lower(root.join("tags", JoinType.LEFT).get("name")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Playlist> playlistSpecification(UUID currentUserId, boolean isAdmin, String q, SearchScope scope) {
        return (root, criteriaQuery, cb) -> {
            criteriaQuery.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            if (scope == SearchScope.OWN) {
                predicates.add(cb.equal(root.get("owner").get("id"), currentUserId));
            } else if (!isAdmin) {
                Predicate isPublic = cb.equal(root.get("visibility"), "public");
                Predicate isOwner = cb.equal(root.get("owner").get("id"), currentUserId);
                predicates.add(cb.or(isPublic, isOwner));
            }

            if (!q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("description"), "")), like),
                        cb.like(cb.lower(root.join("genres", JoinType.LEFT).get("name")), like),
                        cb.like(cb.lower(root.join("tags", JoinType.LEFT).get("name")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Tag> tagSpecification(String q, UUID currentUserId, SearchScope scope) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!q.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + q + "%"));
            }

            if (scope == SearchScope.OWN) {

                var trackSub = query.subquery(UUID.class);
                var track = trackSub.from(Track.class);
                var trackTags = track.join("tags");
                trackSub.select(track.get("id"))
                        .where(
                                cb.equal(trackTags.get("id"), root.get("id")),
                                cb.equal(track.get("uploadedBy").get("id"), currentUserId)
                        );

                var playlistSub = query.subquery(UUID.class);
                var playlist = playlistSub.from(Playlist.class);
                var playlistTags = playlist.join("tags");
                playlistSub.select(playlist.get("id"))
                        .where(
                                cb.equal(playlistTags.get("id"), root.get("id")),
                                cb.equal(playlist.get("owner").get("id"), currentUserId)
                        );

                predicates.add(cb.or(cb.exists(trackSub), cb.exists(playlistSub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }


    private Specification<Genre> genreSpecification(String q, UUID currentUserId, SearchScope scope) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!q.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + q + "%"));
            }

            if (scope == SearchScope.OWN) {
                var trackSub = query.subquery(UUID.class);
                var track = trackSub.from(Track.class);
                var trackGenres = track.join("genres");
                trackSub.select(track.get("id"))
                        .where(
                                cb.equal(trackGenres.get("id"), root.get("id")),
                                cb.equal(track.get("uploadedBy").get("id"), currentUserId)
                        );

                var playlistSub = query.subquery(UUID.class);
                var playlist = playlistSub.from(Playlist.class);
                var playlistGenres = playlist.join("genres");
                playlistSub.select(playlist.get("id"))
                        .where(
                                cb.equal(playlistGenres.get("id"), root.get("id")),
                                cb.equal(playlist.get("owner").get("id"), currentUserId)
                        );

                predicates.add(cb.or(cb.exists(trackSub), cb.exists(playlistSub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<User> userSpecification(UUID currentUserId, String q, SearchScope scope) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("isActive")));

            if (scope == SearchScope.OWN) {
                predicates.add(cb.equal(root.get("id"), currentUserId));
            } else {
                predicates.add(cb.notEqual(root.get("id"), currentUserId));
            }

            if (!q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("displayName"), "")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}