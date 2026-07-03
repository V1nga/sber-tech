package ru.sbertech.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sbertech.library.entity.User;

import java.util.Optional;

/**
 * Репозиторий пользователей: {@link JpaRepository} даёт готовый CRUD,
 * реализацию Spring Data генерирует сама.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Для проверки уникальности email при создании (без исключений по id). */
    boolean existsByEmailIgnoreCase(String email);

    /** То же самое при редактировании - исключает самого редактируемого пользователя. */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /** Логин по email для Spring Security. */
    Optional<User> findByEmail(String email);
}
