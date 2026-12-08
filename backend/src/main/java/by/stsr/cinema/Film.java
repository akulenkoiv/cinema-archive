package by.stsr.cinema;

import jakarta.persistence.*;

@Entity
@Table(name = "films")
class Film {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String title;

    @Column(nullable = false, length = 100)
    String director;

    @Column(nullable = false, length = 50)
    String genre;

    @Column(name = "release_year", nullable = false)
    int year;

    @Column(nullable = false, length = 1200)
    String description;
}
