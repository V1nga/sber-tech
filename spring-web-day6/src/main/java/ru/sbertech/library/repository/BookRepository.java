package ru.sbertech.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.sbertech.library.entity.Book;
import ru.sbertech.library.entity.User;

import java.util.List;

/**
 * Репозиторий книг: CRUD из {@link JpaRepository} + поиск по названию (query derivation)
 * + выборки по владельцу для обычных пользователей (видят только свои книги).
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /** SELECT * FROM books WHERE LOWER(title) LIKE LOWER('%?%'). */
    List<Book> findByTitleContainingIgnoreCaseOrderByTitleAsc(String titlePart);

    List<Book> findByUserOrderByTitleAsc(User user);

    List<Book> findByUserAndTitleContainingIgnoreCaseOrderByTitleAsc(User user, String titlePart);

    @Query("select b.user.id, count(b) from Book b where b.user is not null group by b.user.id")
    List<Object[]> countGroupedByOwner();
}
