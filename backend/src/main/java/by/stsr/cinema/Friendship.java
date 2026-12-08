package by.stsr.cinema;

import jakarta.persistence.*;

@Entity
@Table(name = "friendships", uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "friend_id"}))
class Friendship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    Account owner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "friend_id")
    Account friend;
}
