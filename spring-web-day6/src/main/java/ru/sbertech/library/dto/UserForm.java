package ru.sbertech.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.sbertech.library.entity.Role;

/**
 * Form-DTO пользователя из HTML-формы: входные данные + правила валидации.
 * {@code password} обязателен при создании и необязателен при редактировании
 * (пусто = пароль не меняется) - это проверяется в контроллере, а не аннотацией.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserForm {

    @NotBlank(message = "Имя обязательно")
    private String name;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный email")
    private String email;

    private String password;

    private Role role = Role.USER;
}
