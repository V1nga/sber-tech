package ru.sbertech.springweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Домашнее задание (**): калькулятор на сложение и вычитание.
 * <p>
 * Демонстрирует совместное использование двух способов получить данные из URL:
 * <ul>
 *     <li>{@link PathVariable} - операция берётся из пути ({@code /calc/add});</li>
 *     <li>{@link RequestParam} - операнды берутся из query-параметров
 *         ({@code ?a=2&b=3}).</li>
 * </ul>
 * Результат передаётся в шаблон {@code templates/calc.html} через {@link Model}.
 * Пример: {@code GET /calc/add?a=2&b=3} вернёт 5, а {@code /calc/subtract?a=5&b=2} - 3.
 */
@Controller
public class CalculatorController {

    /**
     * Выполняет арифметическую операцию над двумя числами и кладёт результат в Model.
     * Для неизвестной операции результат не заполняется - шаблон покажет подсказку.
     *
     * @param operation операция из пути: {@code add} (сложение) или {@code subtract} (вычитание)
     * @param a первое число из параметра {@code a}
     * @param b второе число из параметра {@code b}
     * @param model данных для представления
     * @return имя представления {@code calc}
     */
    @GetMapping("/calc/{operation}")
    public String calculate(@PathVariable String operation, @RequestParam double a, @RequestParam double b, Model model) {
        model.addAttribute("operation", operation);

        String sign;
        double result;
        switch (operation) {
            case "add" -> {
                result = a + b;
                sign = "+";
            }
            case "subtract" -> {
                result = a - b;
                sign = "-";
            }
            default -> {
                return "calc";
            }
        }

        model.addAttribute("a", format(a));
        model.addAttribute("b", format(b));
        model.addAttribute("sign", sign);
        model.addAttribute("result", format(result));

        return "calc";
    }

    /**
     * Печатает целые значения без дробной части ({@code 5} вместо {@code 5.0}).
     */
    private String format(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return Long.toString((long) value);
        }

        return Double.toString(value);
    }
}
