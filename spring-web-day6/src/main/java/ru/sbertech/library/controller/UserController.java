package ru.sbertech.library.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.sbertech.library.dto.UserForm;
import ru.sbertech.library.dto.UserView;
import ru.sbertech.library.entity.Role;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.service.BookService;
import ru.sbertech.library.service.UserService;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * CRUD пользователей/учётных записей - доступен только ADMIN, что обеспечивает
 * {@code @PreAuthorize} ниже (в {@link ru.sbertech.library.security.SecurityConfig}
 * этот путь URL-матчером не ограничен). Вход через {@link UserForm} (+валидация),
 * выход через {@link UserView}; сущность наружу не отдаётся. Мутации - POST + redirect
 * (PRG). Пароль обязателен только при создании; при редактировании пустое значение
 * оставляет прежний пароль.
 */
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;
    private final BookService bookService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", toViews());
        model.addAttribute("roles", Role.values());
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserForm());
        }

        return "users";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors() && userService.isEmailTaken(form.getEmail(), null)) {
            result.rejectValue("email", "duplicate", "Пользователь с таким email уже существует");
        }
        if (!result.hasErrors() && (form.getPassword() == null || form.getPassword().isBlank())) {
            result.rejectValue("password", "required", "Пароль обязателен");
        }
        if (result.hasErrors()) {
            model.addAttribute("users", toViews());
            model.addAttribute("roles", Role.values());

            return "users";
        }
        userService.create(form.getName(), form.getEmail(), form.getPassword(), form.getRole());
        redirect.addFlashAttribute("message", "Пользователь \"" + form.getName() + "\" добавлен");

        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            redirect.addFlashAttribute("error", "Пользователь не найден");

            return "redirect:/users";
        }
        User u = user.get();
        model.addAttribute("userForm", new UserForm(u.getName(), u.getEmail(), "", u.getRole()));
        model.addAttribute("userId", id);
        model.addAttribute("roles", Role.values());

        return "user-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("userForm") UserForm form, BindingResult result, Model model, RedirectAttributes redirect, Principal principal) {
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            redirect.addFlashAttribute("error", "Пользователь не найден");

            return "redirect:/users";
        }
        if (!result.hasErrors() && userService.isEmailTaken(form.getEmail(), id)) {
            result.rejectValue("email", "duplicate", "Email занят другим пользователем");
        }
        if (!result.hasErrors() && isSelf(id, principal) && form.getRole() != Role.ADMIN) {
            result.rejectValue("role", "self-demote", "Нельзя снять роль ADMIN с самого себя");
        }
        if (result.hasErrors()) {
            model.addAttribute("userId", id);
            model.addAttribute("roles", Role.values());

            return "user-edit";
        }
        userService.update(user.get(), form.getName(), form.getEmail(), form.getPassword(), form.getRole());
        redirect.addFlashAttribute("message", "Пользователь обновлён");

        return "redirect:/users";
    }

    /** Удаляет пользователя каскадно с книгами. Свою же учётную запись удалить нельзя. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect, Principal principal) {
        if (isSelf(id, principal)) {
            redirect.addFlashAttribute("error", "Нельзя удалить свою же учётную запись");

            return "redirect:/users";
        }
        userService.deleteById(id);
        redirect.addFlashAttribute("message", "Пользователь удалён");

        return "redirect:/users";
    }

    private List<UserView> toViews() {
        Map<Long, Long> bookCounts = bookService.countByOwner();

        return userService.findAll().stream()
                .map(u -> UserView.from(u, bookCounts.getOrDefault(u.getId(), 0L)))
                .toList();
    }

    private boolean isSelf(Long id, Principal principal) {
        return userService.findByEmail(principal.getName())
                .map(User::getId)
                .map(id::equals)
                .orElse(false);
    }
}
