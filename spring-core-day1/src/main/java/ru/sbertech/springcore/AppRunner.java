package ru.sbertech.springcore;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.sbertech.springcore.service.AuditService;
import ru.sbertech.springcore.service.GreetingService;

/**
 * Бин, запускающий демонстрационную бизнес-логику сразу после создания контекста.
 * Зависимости внедряются через конструктор - без явного {@code getBean()} в {@link Main}.
 */
@Component
public class AppRunner {

    private final GreetingService greetingService;
    private final AuditService auditService;

    @Autowired
    public AppRunner(GreetingService greetingService, AuditService auditService) {
        this.greetingService = greetingService;
        this.auditService = auditService;
    }

    /**
     * Вызывается Spring-контейнером сразу после внедрения зависимостей.
     */
    @PostConstruct
    public void run() {
        String name = "Александр";
        String greeting = greetingService.greet(name);
        System.out.println(greeting);

        auditService.recordEvent(name, greeting);
    }
}
