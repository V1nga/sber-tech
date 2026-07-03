package ru.sbertech.library.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.sbertech.library.dto.BookForm;
import ru.sbertech.library.dto.BookView;
import ru.sbertech.library.dto.UserView;
import ru.sbertech.library.entity.Book;
import ru.sbertech.library.entity.Role;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.service.BookService;
import ru.sbertech.library.service.UserService;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

/**
 * CRUD книг: вход через {@link BookForm} (+валидация), выход через {@link BookView}.
 * Доступ - любому аутентифицированному (см. {@link ru.sbertech.library.security.SecurityConfig}),
 * но видимость и владение зависят от роли: ADMIN видит и редактирует книги всех
 * пользователей и может назначить владельца; обычный USER видит только свои книги,
 * новые книги автоматически становятся его, а чужие книги ему недоступны.
 */
@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model, Principal principal) {
        User current = currentUser(principal);
        boolean admin = isAdmin(current);
        model.addAttribute("books", toViews(search, admin, current));
        model.addAttribute("users", admin ? userViews() : List.of());
        model.addAttribute("isAdmin", admin);
        model.addAttribute("search", search);
        if (!model.containsAttribute("bookForm")) {
            model.addAttribute("bookForm", new BookForm());
        }

        return "books";
    }

    @PostMapping
    public String create(@RequestParam(required = false) String search, @Valid @ModelAttribute("bookForm") BookForm form, BindingResult result, Model model, RedirectAttributes redirect, Principal principal) {
        User current = currentUser(principal);
        boolean admin = isAdmin(current);
        if (result.hasErrors()) {
            model.addAttribute("books", toViews(search, admin, current));
            model.addAttribute("users", admin ? userViews() : List.of());
            model.addAttribute("isAdmin", admin);

            return "books";
        }
        User owner = admin ? resolveOwner(form.getUserId()) : current;
        bookService.create(form.getTitle(), form.getAuthor(), owner);
        redirect.addFlashAttribute("message", "Книга \"" + form.getTitle() + "\" добавлена");

        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect, Principal principal) {
        User current = currentUser(principal);
        boolean admin = isAdmin(current);
        Optional<Book> book = bookService.findById(id);
        if (book.isEmpty() || (!admin && !bookService.isOwnedBy(book.get(), current))) {
            redirect.addFlashAttribute("error", "Книга не найдена");

            return "redirect:/books";
        }
        Book b = book.get();
        Long ownerId = b.getUser() != null ? b.getUser().getId() : null;
        model.addAttribute("bookForm", new BookForm(b.getTitle(), b.getAuthor(), ownerId));
        model.addAttribute("bookId", id);
        model.addAttribute("users", admin ? userViews() : List.of());
        model.addAttribute("isAdmin", admin);

        return "book-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("bookForm") BookForm form, BindingResult result, Model model, RedirectAttributes redirect, Principal principal) {
        User current = currentUser(principal);
        boolean admin = isAdmin(current);
        Optional<Book> book = bookService.findById(id);
        if (book.isEmpty() || (!admin && !bookService.isOwnedBy(book.get(), current))) {
            redirect.addFlashAttribute("error", "Книга не найдена");

            return "redirect:/books";
        }
        if (result.hasErrors()) {
            model.addAttribute("bookId", id);
            model.addAttribute("users", admin ? userViews() : List.of());
            model.addAttribute("isAdmin", admin);

            return "book-edit";
        }
        User owner = admin ? resolveOwner(form.getUserId()) : current;
        bookService.update(book.get(), form.getTitle(), form.getAuthor(), owner);
        redirect.addFlashAttribute("message", "Книга обновлена");

        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect, Principal principal) {
        User current = currentUser(principal);
        boolean admin = isAdmin(current);
        Optional<Book> book = bookService.findById(id);
        if (book.isEmpty() || (!admin && !bookService.isOwnedBy(book.get(), current))) {
            redirect.addFlashAttribute("error", "Книга не найдена");

            return "redirect:/books";
        }
        bookService.deleteById(id);
        redirect.addFlashAttribute("message", "Книга удалена");

        return "redirect:/books";
    }

    private List<BookView> toViews(String search, boolean admin, User current) {
        List<Book> books = admin ? bookService.findAll(search) : bookService.findAllForOwner(current, search);

        return books.stream().map(BookView::from).toList();
    }

    /** Только для выпадающего списка владельца - число книг там не показывается. */
    private List<UserView> userViews() {
        return userService.findAll().stream().map(u -> UserView.from(u, 0)).toList();
    }

    /** Загружает пользователя-владельца по id, либо {@code null}, если не выбран. */
    private User resolveOwner(Long userId) {
        return userId == null ? null : userService.findById(userId).orElse(null);
    }

    private User currentUser(Principal principal) {
        return userService.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Аутентифицированный пользователь не найден: " + principal.getName()));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }
}
