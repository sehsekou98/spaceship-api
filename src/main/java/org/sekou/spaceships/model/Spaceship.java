package org.sekou.spaceships.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(name = "spaceship")
public class Spaceship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, length = 100)
    private String name;

    @Setter
    @Column(name = "series_or_movie", nullable = false, length = 100)
    private String seriesOrMovie;

    @Setter
    @Column(length = 500)
    private String description;

    // JPA requires a no-args construction
    protected Spaceship() {}

    public Spaceship(String name, String seriesOrMovie, String description) {
        this.name = name;
        this.seriesOrMovie = seriesOrMovie;
        this.description = description;
    }

}
