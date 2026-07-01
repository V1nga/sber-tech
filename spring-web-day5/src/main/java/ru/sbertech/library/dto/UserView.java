package ru.sbertech.library.dto;

import ru.sbertech.library.entity.User;

/**
 * View-DTO пользователя: плоские поля + число книг, чтобы шаблон не трогал
 * JPA-сущность и её ленивую связь.
 */
public record UserView(
    Long id,
    String name,
    String email,
    int bookCount
) {

    public static UserView from(User user) {
        return new UserView(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getFavoriteBooks().size()
        );
    }
}
