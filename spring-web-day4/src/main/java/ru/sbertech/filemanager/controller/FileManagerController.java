package ru.sbertech.filemanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.sbertech.filemanager.dto.DirectoryListing;
import ru.sbertech.filemanager.service.FileSystemService;

/**
 * Контроллер файлового менеджера.
 * <p>
 * Единственный эндпоинт {@code GET /} принимает необязательный параметр
 * {@code path}. Если он не передан, сервис открывает домашнюю папку
 * пользователя. Результат (содержимое каталога или текст ошибки) кладётся
 * в {@link Model} и отрисовывается шаблоном {@code templates/files.html}.
 */
@Controller
public class FileManagerController {

    private final FileSystemService fileSystemService;

    public FileManagerController(FileSystemService fileSystemService) {
        this.fileSystemService = fileSystemService;
    }

    /**
     * Показывает содержимое каталога.
     *
     * @param path  абсолютный путь к каталогу из query-параметра {@code path};
     *              необязателен - по умолчанию используется {@code user.home}
     * @param model контейнер данных для представления
     * @return имя представления {@code files}
     */
    @GetMapping("/")
    public String browse(@RequestParam(required = false) String path, Model model) {
        DirectoryListing listing = fileSystemService.list(path);
        model.addAttribute("listing", listing);

        return "files";
    }
}
