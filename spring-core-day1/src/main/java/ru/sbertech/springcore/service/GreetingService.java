package ru.sbertech.springcore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.sbertech.springcore.logging.LoggerService;
import ru.sbertech.springcore.repository.GreetingRepository;

/**
 * Бизнес-сервис формирования приветствия.
 * Использует {@code upperCaseLogger} для логирования своей работы.
 */
@Service
public class GreetingService {

    private final GreetingRepository greetingRepository;
    private final LoggerService loggerService;

    /**
     * @param greetingRepository источник шаблона приветствия
     * @param loggerService реализация логгера, выбранная через {@code @Qualifier}
     */
    @Autowired
    public GreetingService(GreetingRepository greetingRepository, @Qualifier("upperCaseLogger") LoggerService loggerService) {
        this.greetingRepository = greetingRepository;
        this.loggerService = loggerService;
    }

    /**
     * Формирует приветствие для пользователя и логирует процесс.
     *
     * @param name имя пользователя
     * @return готовая строка приветствия
     */
    public String greet(String name) {
        loggerService.log("Формирование приветствия для пользователя: " + name);
        String template = greetingRepository.findGreetingTemplate();
        String result = template.formatted(name);
        loggerService.log("Приветствие сформировано: " + result);

        return result;
    }
}
