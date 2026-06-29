package ru.sbertech.springweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Домашнее задание: эндпоинт {@code /greet}, возвращающий персональное приветствие.
 * <p>
 * Показывает два способа отдать результат:
 * <ul>
 *     <li>{@link #greet(String)} - простой строкой через {@link ResponseBody}
 *         (тело ответа - сам текст, без отдельного представления);</li>
 *     <li>{@link #greetView(String, Model)} - через {@link Model} и шаблон
 *         {@code templates/greeting.html} (передача данных в представление).</li>
 * </ul>
 */
@Controller
@RequestMapping("/greet")
public class GreetingController {

    /**
     * {@code GET /greet?name=...} - возвращает приветствие обычной строкой.
     * <p>
     * Параметр {@code name} необязательный: без него используется значение
     * по умолчанию {@code "гость"}.
     *
     * @param name имя из query-параметра {@code name}
     * @return текст приветствия
     */
    @GetMapping
    @ResponseBody
    public String greet(@RequestParam(defaultValue = "гость") String name) {
        return "Привет, " + name + "!";
    }

    /**
     * {@code GET /greet/view?name=...} - то же приветствие, отрисованное шаблоном.
     * Имя кладётся в {@link Model}, а возвращаемая строка {@code "greeting"} -
     * это имя представления ({@code templates/greeting.html}).
     *
     * @param name  имя из query-параметра {@code name}
     * @param model контейнер данных для представления
     * @return имя представления {@code greeting}
     */
    @GetMapping("/view")
    public String greetView(@RequestParam(defaultValue = "гость") String name, Model model) {
        model.addAttribute("name", name);

        return "greeting";
    }
}
