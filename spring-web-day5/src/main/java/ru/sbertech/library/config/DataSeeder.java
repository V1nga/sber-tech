package ru.sbertech.library.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.service.BookService;
import ru.sbertech.library.service.UserService;

/**
 * Наполняет базу демо-данными при старте через {@link CommandLineRunner}
 * (второй способ из задания - командный раннер, те же CRUD-операции, что и в вебе).
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserService userService;
    private final BookService bookService;

    @Override
    public void run(String... args) {
        if (!userService.findAll().isEmpty()) {
            return;
        }

        User alexander = userService.create("Александр Шитов", "alex@example.com");
        User maria = userService.create("Мария Иванова", "maria@example.com");

        bookService.create("Чистый код", "Роберт Мартин", alexander);
        bookService.create("Effective Java", "Джошуа Блох", alexander);
        bookService.create("Война и мир", "Лев Толстой", maria);
        bookService.create("Грокаем алгоритмы", "Адитья Бхаргава", null);
    }
}
