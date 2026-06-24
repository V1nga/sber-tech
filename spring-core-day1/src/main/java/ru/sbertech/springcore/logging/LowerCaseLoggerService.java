package ru.sbertech.springcore.logging;

import org.springframework.stereotype.Component;

/**
 * Реализация {@link LoggerService}, выводящая сообщения строчными буквами.
 */
@Component("lowerCaseLogger")
public class LowerCaseLoggerService implements LoggerService {

    @Override
    public void log(String message) {
        System.out.println("[lower] " + message.toLowerCase());
    }
}
