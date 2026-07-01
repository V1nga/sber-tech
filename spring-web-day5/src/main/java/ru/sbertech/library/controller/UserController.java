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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.sbertech.library.dto.UserForm;
import ru.sbertech.library.dto.UserView;
import ru.sbertech.library.entity.User;
import ru.sbertech.library.service.UserService;

import java.util.List;
import java.util.Optional;

/**
 * CRUD пользователей: вход через {@link UserForm} (+валидация), выход через
 * {@link UserView}; сущность наружу не отдаётся. Мутации - POST + redirect (PRG).
 */
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", toViews());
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
        if (result.hasErrors()) {
            model.addAttribute("users", toViews());

            return "users";
        }
        userService.create(form.getName(), form.getEmail());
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
        model.addAttribute("userForm", new UserForm(user.get().getName(), user.get().getEmail()));
        model.addAttribute("userId", id);

        return "user-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("userForm") UserForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            redirect.addFlashAttribute("error", "Пользователь не найден");

            return "redirect:/users";
        }
        if (!result.hasErrors() && userService.isEmailTaken(form.getEmail(), id)) {
            result.rejectValue("email", "duplicate", "Email занят другим пользователем");
        }
        if (result.hasErrors()) {
            model.addAttribute("userId", id);

            return "user-edit";
        }
        userService.update(user.get(), form.getName(), form.getEmail());
        redirect.addFlashAttribute("message", "Пользователь обновлён");

        return "redirect:/users";
    }

    /** Удаляет пользователя каскадно с книгами. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        userService.deleteById(id);
        redirect.addFlashAttribute("message", "Пользователь удалён");

        return "redirect:/users";
    }

    private List<UserView> toViews() {
        return userService.findAll().stream().map(UserView::from).toList();
    }
}
