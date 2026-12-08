package by.stsr.cinema;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

record Credentials(@NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,32}") String username,
                   @NotBlank @Size(min = 8, max = 72) String password) {}
record PasswordInput(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
record PrivacyInput(boolean publicCollection) {}
record AccountView(Long id, String username, String role, boolean publicCollection) {}
record PersonView(Long id, String username, boolean publicCollection, boolean friend) {}

record FilmInput(@NotBlank @Size(max = 120) String title,
                 @NotBlank @Size(max = 100) String director,
                 @NotBlank @Size(max = 50) String genre,
                 @Min(1888) @Max(2100) int year,
                 @NotBlank @Size(max = 1200) String description) {}
record FilmView(Long id, String title, String director, String genre, int year, String description) {}
record EntryInput(@NotNull CollectionEntry.Status status, @Min(1) @Max(10) Integer rating) {}
record EntryView(Long id, FilmView film, CollectionEntry.Status status, Integer rating) {}

record ScreeningInput(@NotNull Long filmId, @Min(1) @Max(8) int hall,
                      @NotNull @Future LocalDateTime startsAt,
                      @NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal price) {}
record ScreeningView(Long id, FilmView film, int hall, LocalDateTime startsAt, BigDecimal price) {}
