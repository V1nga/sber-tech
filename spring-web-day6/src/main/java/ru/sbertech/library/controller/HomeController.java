package ru.sbertech.library.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Стартовая страница и страница логина. Раздел пользователей теперь
 * доступен только ADMIN, поэтому по умолчанию все идут на список книг.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/books";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
