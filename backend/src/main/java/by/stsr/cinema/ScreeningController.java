package by.stsr.cinema;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/screenings")
class ScreeningController {
    private final ScreeningService service;

    ScreeningController(ScreeningService service) {
        this.service = service;
    }

    @GetMapping
    List<ScreeningView> list(@RequestParam(defaultValue = "") String q,
                             @RequestParam(defaultValue = "false") boolean includePast) {
        return service.list(q.strip(), includePast);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ScreeningView create(@Valid @RequestBody ScreeningInput input) {
        return service.save(null, input);
    }

    @PutMapping("/{id}")
    ScreeningView update(@PathVariable Long id, @Valid @RequestBody ScreeningInput input) {
        return service.save(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> conflict() {
        return Map.of("message", "На это время в зале уже назначен сеанс");
    }
}
