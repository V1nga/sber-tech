package ru.sbertech.library.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.sbertech.library.repository.UserRepository;

/**
 * Грузит {@link ru.sbertech.library.entity.User} по email (он же логин) и
 * оборачивает в Spring Security {@link UserDetails}: пароль уже в BCrypt,
 * роль - как единственный GrantedAuthority ({@code ROLE_USER}/{@code ROLE_ADMIN}).
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {
        ru.sbertech.library.entity.User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + email));

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles(user.getRole().name())
            .build();
    }
}
