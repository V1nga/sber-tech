package ru.sbertech.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.sbertech.library.entity.Book;

import java.util.List;

/**
 * Репозиторий книг: CRUD из {@link JpaRepository} + поиск по названию (query derivation).
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /** SELECT * FROM books WHERE LOWER(title) LIKE LOWER('%?%'). */
    List<Book> findByTitleContainingIgnoreCaseOrderByTitleAsc(String titlePart);
}
