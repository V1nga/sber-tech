package ru.sbertech.springcore.logging;

import org.springframework.stereotype.Component;

/**
 * Реализация {@link LoggerService}, выводящая сообщения заглавными буквами.
 */
@Component("upperCaseLogger")
public class UpperCaseLoggerService implements LoggerService {

    @Override
    public void log(String message) {
        System.out.println("[UPPER] " + message.toUpperCase());
    }
}
