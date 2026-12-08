package by.stsr.cinema;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "screenings", uniqueConstraints = @UniqueConstraint(columnNames = {"hall", "starts_at"}))
class Screening {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id", nullable = false)
    Film film;

    @Column(nullable = false)
    int hall;

    @Column(name = "starts_at", nullable = false)
    LocalDateTime startsAt;

    @Column(nullable = false, precision = 8, scale = 2)
    BigDecimal price;
}
