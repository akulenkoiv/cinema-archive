package by.stsr.cinema;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
class CinemaController {
    private final AccountRepository accounts;
    private final FilmRepository films;
    private final CollectionRepository collection;
    private final FriendshipRepository friendships;
    private final PasswordEncoder passwords;

    CinemaController(AccountRepository accounts, FilmRepository films, CollectionRepository collection,
                     FriendshipRepository friendships, PasswordEncoder passwords) {
        this.accounts = accounts;
        this.films = films;
        this.collection = collection;
        this.friendships = friendships;
        this.passwords = passwords;
    }

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/me")
    AccountView me(Principal principal) {
        return principal == null ? null : accountView(current(principal));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    AccountView register(@Valid @RequestBody Credentials credentials) {
        Account account = new Account();
        account.username = credentials.username();
        account.password = passwords.encode(checkedPassword(credentials.password()));
        return accountView(accounts.saveAndFlush(account));
    }

    @PutMapping("/me/privacy")
    @Transactional
    AccountView privacy(Principal principal, @RequestBody PrivacyInput input) {
        Account account = current(principal);
        account.publicCollection = input.publicCollection();
        return accountView(account);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void password(Principal principal, @Valid @RequestBody PasswordInput input) {
        Account account = current(principal);
        if (!passwords.matches(input.currentPassword(), account.password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Текущий пароль не подходит");
        }
        account.password = passwords.encode(checkedPassword(input.newPassword()));
    }

    @GetMapping("/films")
    List<FilmView> films(@RequestParam(defaultValue = "") String q) {
        return films.findByTitleContainingIgnoreCaseOrderByTitle(q.strip()).stream()
                .map(CinemaController::filmView).toList();
    }

    @GetMapping("/films/{id}")
    FilmView film(@PathVariable Long id) {
        return filmView(findFilm(id));
    }

    @PostMapping("/films")
    @ResponseStatus(HttpStatus.CREATED)
    FilmView addFilm(@Valid @RequestBody FilmInput input) {
        return filmView(films.save(apply(new Film(), input)));
    }

    @PutMapping("/films/{id}")
    @Transactional
    FilmView updateFilm(@PathVariable Long id, @Valid @RequestBody FilmInput input) {
        return filmView(apply(findFilm(id), input));
    }

    @GetMapping("/collection")
    @Transactional(readOnly = true)
    List<EntryView> collection(Principal principal, @RequestParam(defaultValue = "") String q) {
        return entries(current(principal).id, q);
    }

    @PutMapping("/collection/film/{filmId}")
    @Transactional
    EntryView addToCollection(Principal principal, @PathVariable Long filmId) {
        Account account = current(principal);
        return collection.findByAccountIdAndFilmId(account.id, filmId)
                .map(CinemaController::entryView).orElseGet(() -> {
                    CollectionEntry entry = new CollectionEntry();
                    entry.account = account;
                    entry.film = findFilm(filmId);
                    return entryView(collection.saveAndFlush(entry));
                });
    }

    @PutMapping("/collection/{id}")
    @Transactional
    EntryView updateEntry(Principal principal, @PathVariable Long id, @Valid @RequestBody EntryInput input) {
        CollectionEntry entry = findEntry(principal, id);
        entry.status = input.status();
        entry.rating = input.rating();
        return entryView(entry);
    }

    @DeleteMapping("/collection/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void removeEntry(Principal principal, @PathVariable Long id) {
        collection.delete(findEntry(principal, id));
    }

    @GetMapping("/people")
    @Transactional(readOnly = true)
    List<PersonView> people(Principal principal, @RequestParam(defaultValue = "") String q) {
        Long owner = current(principal).id;
        Set<Long> friendIds = friendships.findByOwnerIdAndFriendUsernameContainingIgnoreCaseOrderByFriendUsername(owner, "")
                .stream().map(link -> link.friend.id).collect(Collectors.toSet());
        return accounts.findByUsernameContainingIgnoreCaseOrderByUsername(q.strip()).stream()
                .filter(account -> !account.id.equals(owner))
                .map(account -> personView(account, friendIds.contains(account.id))).toList();
    }

    @GetMapping("/friends")
    @Transactional(readOnly = true)
    List<PersonView> friends(Principal principal, @RequestParam(defaultValue = "") String q) {
        return friendships.findByOwnerIdAndFriendUsernameContainingIgnoreCaseOrderByFriendUsername(current(principal).id, q.strip())
                .stream().map(link -> personView(link.friend, true)).toList();
    }

    @PutMapping("/friends/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void addFriend(Principal principal, @PathVariable Long id) {
        Account owner = current(principal);
        if (owner.id.equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите другого пользователя");
        }
        if (friendships.findByOwnerIdAndFriendId(owner.id, id).isEmpty()) {
            Friendship link = new Friendship();
            link.owner = owner;
            link.friend = accounts.findById(id).orElseThrow(() -> notFound("Пользователь не найден"));
            friendships.saveAndFlush(link);
        }
    }

    @DeleteMapping("/friends/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void removeFriend(Principal principal, @PathVariable Long id) {
        friendships.findByOwnerIdAndFriendId(current(principal).id, id).ifPresent(friendships::delete);
    }

    @GetMapping("/friends/{id}/collection")
    @Transactional(readOnly = true)
    List<EntryView> friendCollection(Principal principal, @PathVariable Long id, @RequestParam(defaultValue = "") String q) {
        Account friend = friendships.findByOwnerIdAndFriendId(current(principal).id, id)
                .orElseThrow(() -> notFound("Пользователь не в списке друзей")).friend;
        if (!friend.publicCollection) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Коллекция закрыта");
        }
        return entries(id, q);
    }

    @ExceptionHandler(ResponseStatusException.class)
    @ResponseBody
    org.springframework.http.ResponseEntity<Map<String, String>> requestError(ResponseStatusException error) {
        return org.springframework.http.ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> invalidInput() {
        return Map.of("message", "Проверьте заполнение полей");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> duplicate() {
        return Map.of("message", "Такая запись уже существует");
    }

    private CollectionEntry findEntry(Principal principal, Long id) {
        return collection.findByIdAndAccountId(id, current(principal).id)
                .orElseThrow(() -> notFound("Запись не найдена"));
    }

    private List<EntryView> entries(Long accountId, String query) {
        return collection.findByAccountIdAndFilmTitleContainingIgnoreCaseOrderByFilmTitle(accountId, query.strip())
                .stream().map(CinemaController::entryView).toList();
    }

    private Account current(Principal principal) {
        return accounts.findByUsername(principal.getName()).orElseThrow();
    }

    private Film findFilm(Long id) {
        return films.findById(id).orElseThrow(() -> notFound("Фильм не найден"));
    }

    private static String checkedPassword(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль должен занимать не больше 72 байт");
        }
        return password;
    }

    private static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    static Film apply(Film film, FilmInput input) {
        film.title = input.title().strip();
        film.director = input.director().strip();
        film.genre = input.genre().strip();
        film.year = input.year();
        film.description = input.description().strip();
        return film;
    }

    static FilmView filmView(Film film) {
        return new FilmView(film.id, film.title, film.director, film.genre, film.year, film.description);
    }

    private static AccountView accountView(Account account) {
        return new AccountView(account.id, account.username, account.role, account.publicCollection);
    }

    private static PersonView personView(Account account, boolean friend) {
        return new PersonView(account.id, account.username, account.publicCollection, friend);
    }

    private static EntryView entryView(CollectionEntry entry) {
        return new EntryView(entry.id, filmView(entry.film), entry.status, entry.rating);
    }
}
