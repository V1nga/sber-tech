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
import ru.sbertech.library.entity.User;
import ru.sbertech.library.service.BookService;
import ru.sbertech.library.service.UserService;

import java.util.List;
import java.util.Optional;

/**
 * CRUD книг: вход через {@link BookForm} (+валидация), выход через {@link BookView}.
 * Пользователи для выбора владельца отдаются как {@link UserView}.
 */
@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final UserService userService;

    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("books", toViews(search));
        model.addAttribute("users", userViews());
        model.addAttribute("search", search);
        if (!model.containsAttribute("bookForm")) {
            model.addAttribute("bookForm", new BookForm());
        }

        return "books";
    }

    @PostMapping
    public String create(@RequestParam(required = false) String search, @Valid @ModelAttribute("bookForm") BookForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("books", toViews(search));
            model.addAttribute("users", userViews());

            return "books";
        }
        bookService.create(form.getTitle(), form.getAuthor(), resolveOwner(form.getUserId()));
        redirect.addFlashAttribute("message", "Книга \"" + form.getTitle() + "\" добавлена");

        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<Book> book = bookService.findById(id);
        if (book.isEmpty()) {
            redirect.addFlashAttribute("error", "Книга не найдена");

            return "redirect:/books";
        }
        Book b = book.get();
        Long ownerId = b.getUser() != null ? b.getUser().getId() : null;
        model.addAttribute("bookForm", new BookForm(b.getTitle(), b.getAuthor(), ownerId));
        model.addAttribute("bookId", id);
        model.addAttribute("users", userViews());

        return "book-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("bookForm") BookForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        Optional<Book> book = bookService.findById(id);
        if (book.isEmpty()) {
            redirect.addFlashAttribute("error", "Книга не найдена");

            return "redirect:/books";
        }
        if (result.hasErrors()) {
            model.addAttribute("bookId", id);
            model.addAttribute("users", userViews());

            return "book-edit";
        }
        bookService.update(book.get(), form.getTitle(), form.getAuthor(), resolveOwner(form.getUserId()));
        redirect.addFlashAttribute("message", "Книга обновлена");

        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        bookService.deleteById(id);
        redirect.addFlashAttribute("message", "Книга удалена");

        return "redirect:/books";
    }

    private List<BookView> toViews(String search) {
        return bookService.findAll(search).stream().map(BookView::from).toList();
    }

    private List<UserView> userViews() {
        return userService.findAll().stream().map(UserView::from).toList();
    }

    /** Загружает пользователя-владельца по id, либо {@code null}, если не выбран. */
    private User resolveOwner(Long userId) {
        return userId == null ? null : userService.findById(userId).orElse(null);
    }
}
