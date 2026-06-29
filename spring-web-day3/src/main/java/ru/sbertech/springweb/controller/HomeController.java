package ru.sbertech.springweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Базовый контроллер - демонстрирует основы Spring Web MVC из практики Дня 3:
 * <ul>
 *     <li>GET-метод, отрисовывающий представление ({@code templates/index.html});</li>
 *     <li>переадресацию на статическую страницу ({@code static/welcome.html});</li>
 *     <li>POST-метод, читающий параметр через {@link RequestParam}.</li>
 * </ul>
 * Класс помечен {@link Controller}: его методы возвращают имя представления,
 * а Spring MVC находит соответствующий шаблон и отрисовывает его.
 */
@Controller
public class HomeController {

    /**
     * Стартовая страница со списком эндпоинтов.
     *
     * @return имя представления {@code index}
     */
    @GetMapping("/")
    public String home() {
        return "index";
    }

    /**
     * Демонстрирует переадресацию: префикс {@code redirect:} заставляет Spring
     * отправить браузеру HTTP-редирект на статическую страницу, которую
     * Spring Boot отдаёт из каталога {@code src/main/resources/static}.
     *
     * @return инструкция редиректа на {@code /welcome.html}
     */
    @GetMapping("/static-page")
    public String staticPage() {
        return "redirect:/welcome.html";
    }

    /**
     * POST-метод: принимает текст из формы (или query-параметра) и показывает его
     * на странице. Значение кладётся в {@link Model}, а Thymeleaf экранирует вывод
     * автоматически, поэтому пользовательский ввод безопасен.
     *
     * @param message текст сообщения из параметра запроса {@code message}
     * @param model   контейнер данных для представления
     * @return имя представления {@code echo}
     */
    @PostMapping("/echo")
    public String echo(@RequestParam String message, Model model) {
        model.addAttribute("message", message);

        return "echo";
    }
}
