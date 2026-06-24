package ru.sbertech.springcore.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * JavaConfig-конфигурация контекста приложения.
 * Включает сканирование компонентов в пакете {@code ru.sbertech.springcore}.
 */
@Configuration
@ComponentScan(basePackages = "ru.sbertech.springcore")
public class AppConfig {
}
