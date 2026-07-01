package ru.sbertech.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sbertech.library.entity.User;

/**
 * Репозиторий пользователей: {@link JpaRepository} даёт готовый CRUD,
 * реализацию Spring Data генерирует сама.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
}
