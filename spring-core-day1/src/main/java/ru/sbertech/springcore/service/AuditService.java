package ru.sbertech.springcore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.sbertech.springcore.logging.LoggerService;

/**
 * Сервис аудита событий приветствия.
 * Использует {@code lowerCaseLogger} - другую реализацию логгера,
 * чем {@link GreetingService}, что демонстрирует разрешение конфликта бинов через {@code @Qualifier}.
 */
@Service
public class AuditService {

    private final LoggerService loggerService;

    /**
     * @param loggerService реализация логгера, выбранная через {@code @Qualifier}
     */
    @Autowired
    public AuditService(@Qualifier("lowerCaseLogger") LoggerService loggerService) {
        this.loggerService = loggerService;
    }

    /**
     * Записывает в лог факт выдачи приветствия пользователю.
     *
     * @param name имя пользователя
     * @param greetingResult текст приветствия, которое было показано пользователю
     */
    public void recordEvent(String name, String greetingResult) {
        loggerService.log("AUDIT: пользователь '" + name + "' получил приветствие -> " + greetingResult);
    }
}
