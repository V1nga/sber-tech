package ru.sbertech.filemanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа веб-приложения Дня 4 - простого файлового менеджера.
 * <p>
 * Приложение позволяет через браузер просматривать содержимое файловой системы
 * сервера: переходить по каталогам и видеть размер и дату изменения файлов.
 * Веб-слой и встроенный Tomcat поднимаются автоконфигурацией Spring Boot.
 */
@SpringBootApplication
public class Day4Application {

    public static void main(String[] args) {
        SpringApplication.run(Day4Application.class, args);
    }
}
