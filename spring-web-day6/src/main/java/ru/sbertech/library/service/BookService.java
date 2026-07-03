package ru.sbertech.library.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sbertech.library.entity.Book;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.repository.BookRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** CRUD-сервис книг поверх {@link BookRepository} + поиск по названию (query derivation). */
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    /** Все книги или результат поиска по названию - для ADMIN. */
    public List<Book> findAll(String search) {
        if (search != null && !search.isBlank()) {
            return bookRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(search.trim());
        }

        return bookRepository.findAll();
    }

    /** Книги конкретного владельца или результат поиска среди них - для обычного USER. */
    public List<Book> findAllForOwner(User owner, String search) {
        if (search != null && !search.isBlank()) {
            return bookRepository.findByUserAndTitleContainingIgnoreCaseOrderByTitleAsc(owner, search.trim());
        }

        return bookRepository.findByUserOrderByTitleAsc(owner);
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    public Book create(String title, String author, User owner) {
        Book book = new Book(title, author);
        book.setUser(owner);

        return bookRepository.save(book);
    }

    /** {@code owner == null} снимает владельца. */
    public void update(Book book, String title, String author, User owner) {
        book.setTitle(title);
        book.setAuthor(author);
        book.setUser(owner);
        bookRepository.save(book);
    }

    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public boolean isOwnedBy(Book book, User user) {
        return book.getUser() != null && book.getUser().getId().equals(user.getId());
    }

    /** Число книг на владельца одним запросом - для списка пользователей. */
    public Map<Long, Long> countByOwner() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : bookRepository.countGroupedByOwner()) {
            counts.put((Long) row[0], (Long) row[1]);
        }

        return counts;
    }
}
