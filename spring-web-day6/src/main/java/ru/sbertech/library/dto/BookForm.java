package ru.sbertech.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Form-DTO книги из HTML-формы. Поле {@code userId} (владелец) необязательно.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookForm {

    @NotBlank(message = "Название обязательно")
    private String title;

    @NotBlank(message = "Автор обязателен")
    private String author;

    /** id пользователя-владельца; {@code null} - без владельца. */
    private Long userId;
}
