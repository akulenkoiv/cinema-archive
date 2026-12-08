package by.stsr.cinema;

import jakarta.persistence.*;

@Entity
@Table(name = "collection_entries", uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "film_id"}))
class CollectionEntry {
    enum Status { PLANNED, WATCHED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "account_id")
    Account account;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id")
    Film film;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Status status = Status.PLANNED;

    Integer rating;
}
