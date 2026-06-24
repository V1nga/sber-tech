package ru.sbertech.springcore.repository;

/**
 * Источник шаблона приветствия.
 */
public interface GreetingRepository {

    /**
     * @return шаблон приветствия с плейсхолдером {@code %s} для имени пользователя
     */
    String findGreetingTemplate();
}
