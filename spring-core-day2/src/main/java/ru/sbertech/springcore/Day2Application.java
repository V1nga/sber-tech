package ru.sbertech.springcore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа Spring Boot приложения для Дня 2.
 * <p>
 * Аннотация {@link SpringBootApplication} включает автоконфигурацию и
 * сканирование компонентов в пакете {@code ru.sbertech.springcore} и ниже.
 * Контекст поднимается одной строкой, а вся демонстрация (жизненный цикл,
 * области видимости, чтение свойств) выполняется внутри бинов.
 */
@SpringBootApplication
public class Day2Application {

    public static void main(String[] args) {
        SpringApplication.run(Day2Application.class, args);
    }
}
