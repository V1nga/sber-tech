package ru.sbertech.springcore;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.sbertech.springcore.config.AppConfig;

/**
 * Точка входа: поднимает Spring-контекст из {@link AppConfig}.
 * Вся бизнес-логика выполняется внутри {@link AppRunner#run()}
 * через {@code @PostConstruct} - без явного {@code getBean()}.
 */
public class Main {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {}
    }
}
