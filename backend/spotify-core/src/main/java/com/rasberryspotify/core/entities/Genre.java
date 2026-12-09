package com.rasberryspotify.core.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "genres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Builder.Default
    @ManyToMany(mappedBy = "genres")
    private Set<Track> tracks = new HashSet<>();

    @Builder.Default
    @ManyToMany(mappedBy = "genres")
    private Set<Playlist> playlists = new HashSet<>();
}
