package by.stsr.cinema;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);
    List<Account> findByUsernameContainingIgnoreCaseOrderByUsername(String username);
}

interface FilmRepository extends JpaRepository<Film, Long> {
    List<Film> findByTitleContainingIgnoreCaseOrderByTitle(String title);
}

interface CollectionRepository extends JpaRepository<CollectionEntry, Long> {
    @EntityGraph(attributePaths = "film")
    List<CollectionEntry> findByAccountIdAndFilmTitleContainingIgnoreCaseOrderByFilmTitle(Long accountId, String title);
    Optional<CollectionEntry> findByAccountIdAndFilmId(Long accountId, Long filmId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CollectionEntry> findByIdAndAccountId(Long id, Long accountId);
}

interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    List<Friendship> findByOwnerIdAndFriendUsernameContainingIgnoreCaseOrderByFriendUsername(Long ownerId, String name);
    Optional<Friendship> findByOwnerIdAndFriendId(Long ownerId, Long friendId);
}

interface ScreeningRepository extends JpaRepository<Screening, Long> {
    @EntityGraph(attributePaths = "film")
    List<Screening> findByFilmTitleContainingIgnoreCaseOrderByStartsAtAscIdAsc(String title);

    @EntityGraph(attributePaths = "film")
    List<Screening> findByStartsAtGreaterThanEqualAndFilmTitleContainingIgnoreCaseOrderByStartsAtAscIdAsc(
            LocalDateTime from, String title);
}
