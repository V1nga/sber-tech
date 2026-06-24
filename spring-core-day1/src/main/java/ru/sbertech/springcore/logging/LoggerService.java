package ru.sbertech.springcore.logging;

/**
 * Сервис логирования. Имеет несколько реализаций, между которыми
 * Spring разрешает конфликт через {@code @Qualifier}.
 */
public interface LoggerService {

    /**
     * Записывает сообщение в лог.
     *
     * @param message текст сообщения
     */
    void log(String message);
}
