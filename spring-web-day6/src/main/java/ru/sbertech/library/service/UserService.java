package ru.sbertech.library.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.sbertech.library.entity.Role;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/** CRUD-сервис пользователей поверх {@link UserRepository} + проверка уникальности email. */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User create(String name, String email, String rawPassword, Role role) {
        return userRepository.save(new User(name, email, passwordEncoder.encode(rawPassword), role));
    }

    /** {@code rawPassword} пустой/{@code null} - пароль не меняется. */
    public void update(User user, String name, String email, String rawPassword, Role role) {
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        }
        userRepository.save(user);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    /** Занят ли email кем-то ещё; {@code exceptId} исключает самого редактируемого. */
    public boolean isEmailTaken(String email, Long exceptId) {
        return exceptId == null
                ? userRepository.existsByEmailIgnoreCase(email)
                : userRepository.existsByEmailIgnoreCaseAndIdNot(email, exceptId);
    }
}
