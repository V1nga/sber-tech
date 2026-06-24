package ru.sbertech.springcore.repository;

import org.springframework.stereotype.Repository;

/**
 * Реализация {@link GreetingRepository} с захардкоженным шаблоном приветствия.
 */
@Repository
public class GreetingRepositoryImpl implements GreetingRepository {

    @Override
    public String findGreetingTemplate() {
        return "Привет, %s! Добро пожаловать в Spring.";
    }
}
