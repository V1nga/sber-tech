package ru.sbertech.library.dto;

import ru.sbertech.library.entity.Book;
import ru.sbertech.library.entity.User;

/**
 * View-DTO книги: имя владельца ({@code null}, если его нет) разворачивается при
 * маппинге, чтобы шаблон не обращался к ленивой связи {@code book.user}.
 */
public record BookView(
    Long id,
    String title,
    String author,
    String ownerName
) {

    public static BookView from(Book book) {
        User owner = book.getUser();

        return new BookView(
            book.getId(),
            book.getTitle(),
            book.getAuthor(),
            owner != null ? owner.getName() : null
        );
    }
}
