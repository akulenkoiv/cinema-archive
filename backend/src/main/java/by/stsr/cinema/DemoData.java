package by.stsr.cinema;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
class DemoData {
    @Bean
    CommandLineRunner loadData(AccountRepository accounts, FilmRepository films, PasswordEncoder passwords) {
        return args -> {
            String adminPassword = System.getenv("CINEMA_ADMIN_PASSWORD");
            if (adminPassword != null && !adminPassword.isBlank()
                    && accounts.findByUsername("admin").isEmpty()) {
                Account admin = new Account();
                admin.username = "admin";
                admin.role = "ADMIN";
                admin.password = passwords.encode(adminPassword);
                accounts.save(admin);
            }

            if (films.count() == 0) {
                List<FilmInput> items = List.of(
                        new FilmInput("Интерстеллар", "Кристофер Нолан", "Фантастика", 2014,
                                "Группа исследователей отправляется за пределы Солнечной системы в поисках нового дома для человечества."),
                        new FilmInput("Дюна", "Дени Вильнёв", "Фантастика", 2021,
                                "Пол Атрейдес прибывает на пустынную планету Арракис, от которой зависит будущее империи."),
                        new FilmInput("Отель «Гранд Будапешт»", "Уэс Андерсон", "Комедия", 2014,
                                "Консьерж престижного отеля и его юный помощник оказываются втянуты в историю с наследством."),
                        new FilmInput("Начало", "Кристофер Нолан", "Триллер", 2010,
                                "Команда специалистов проникает в сны, чтобы провести необычную операцию."),
                        new FilmInput("Прибытие", "Дени Вильнёв", "Фантастика", 2016,
                                "Лингвист помогает установить контакт с гостями, чьи корабли появились на Земле."),
                        new FilmInput("Унесённые призраками", "Хаяо Миядзаки", "Анимация", 2001,
                                "Тихиро попадает в мир духов и пытается спасти родителей.")
                );
                films.saveAll(items.stream().map(input -> CinemaController.apply(new Film(), input)).toList());
            }
        };
    }
}
