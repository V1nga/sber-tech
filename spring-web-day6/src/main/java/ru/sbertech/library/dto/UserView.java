package ru.sbertech.library.dto;

import ru.sbertech.library.entity.User;

/**
 * View-DTO пользователя: плоские поля + число книг, чтобы шаблон не трогал
 * JPA-сущность и её ленивую связь. {@code bookCount} передаётся отдельно
 * (см. {@link ru.sbertech.library.service.BookService#countByOwner()}), а не
 * читается из {@code user.getFavoriteBooks().size()} - иначе на каждого
 * пользователя в списке уходил бы отдельный запрос (N+1).
 */
public record UserView(
    Long id,
    String name,
    String email,
    String role,
    long bookCount
) {

    public static UserView from(User user, long bookCount) {
        return new UserView(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name(),
            bookCount
        );
    }
}
