package ru.sbertech.library.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Стартовая страница: перенаправляет на список пользователей.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/users";
    }
}
