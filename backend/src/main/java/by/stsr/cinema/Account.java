package by.stsr.cinema;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 32)
    String username;

    @Column(nullable = false)
    String password;

    @Column(nullable = false, length = 5)
    String role = "USER";

    @Column(nullable = false)
    boolean publicCollection = true;
}
