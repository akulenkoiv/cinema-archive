package by.stsr.cinema;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
class ScreeningService {
    private final ScreeningRepository screenings;
    private final FilmRepository films;

    ScreeningService(ScreeningRepository screenings, FilmRepository films) {
        this.screenings = screenings;
        this.films = films;
    }

    @Transactional(readOnly = true)
    public List<ScreeningView> list(String title, boolean includePast) {
        List<Screening> result = includePast
                ? screenings.findByFilmTitleContainingIgnoreCaseOrderByStartsAtAscIdAsc(title)
                : screenings.findByStartsAtGreaterThanEqualAndFilmTitleContainingIgnoreCaseOrderByStartsAtAscIdAsc(
                        LocalDateTime.now(), title);
        return result.stream().map(this::view).toList();
    }

    @Transactional
    public ScreeningView save(Long id, ScreeningInput input) {
        Screening screening = id == null ? new Screening() : find(id);
        screening.film = films.findById(input.filmId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильм не найден"));
        screening.hall = input.hall();
        screening.startsAt = input.startsAt();
        screening.price = input.price();
        return view(screenings.saveAndFlush(screening));
    }

    @Transactional
    public void delete(Long id) {
        screenings.delete(find(id));
    }

    private Screening find(Long id) {
        return screenings.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Сеанс не найден"));
    }

    private ScreeningView view(Screening screening) {
        Film film = (Film) Hibernate.unproxy(screening.film);
        return new ScreeningView(screening.id, CinemaController.filmView(film), screening.hall, screening.startsAt, screening.price);
    }
}
