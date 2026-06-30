package ru.sbertech.filemanager.service;

import org.springframework.stereotype.Service;
import ru.sbertech.filemanager.dto.DirectoryListing;
import ru.sbertech.filemanager.dto.FileInfo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Сервис обхода файловой системы сервера.
 * <p>
 * Отвечает за выбор стартового каталога, чтение содержимого через
 * {@link Files#list(Path)} и аккуратную обработку ошибок: вместо исключения
 * наружу отдаётся {@link DirectoryListing} с заполненным полем {@code error}.
 */
@Service
public class FileSystemService {

    /**
     * Каталоги показываем выше файлов, внутри группы - по имени без учёта регистра.
     */
    private static final Comparator<FileInfo> BY_TYPE_THEN_NAME =
            Comparator.comparing(FileInfo::directory).reversed()
                    .thenComparing(FileInfo::name, String.CASE_INSENSITIVE_ORDER);

    /**
     * Возвращает содержимое каталога для отображения.
     *
     * @param pathParam путь из параметра запроса; если {@code null}/пустой - берётся
     *                  домашняя папка пользователя ({@code user.home})
     * @return модель страницы со списком файлов либо с текстом ошибки
     */
    public DirectoryListing list(String pathParam) {
        String raw = resolveStartPath(pathParam);

        Path dir;
        try {
            dir = Paths.get(raw).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            return error(raw, null, "Некорректный путь: " + raw);
        }

        String current = dir.toString();
        String parent = dir.getParent() != null ? dir.getParent().toString() : null;

        if (!Files.exists(dir)) {
            return error(current, parent, "Путь не существует: " + current);
        }
        if (!Files.isDirectory(dir)) {
            return error(current, parent, "Это не каталог, а файл: " + current);
        }
        if (!Files.isReadable(dir)) {
            return error(current, parent, "Каталог недоступен для чтения: " + current);
        }

        try (Stream<Path> stream = Files.list(dir)) {
            List<FileInfo> files = stream
                .map(this::toFileInfo)
                .sorted(BY_TYPE_THEN_NAME)
                .toList();

            return new DirectoryListing(current, parent, files, null);
        } catch (IOException | SecurityException e) {
            return error(current, parent, "Не удалось прочитать каталог: " + e.getMessage());
        }
    }

    /**
     * Превращает путь в DTO. Возможные ошибки доступа к атрибутам отдельного
     * элемента не должны рушить весь список, поэтому они гасятся значениями
     * по умолчанию (размер 0, дата - эпоха).
     */
    private FileInfo toFileInfo(Path path) {
        boolean directory = Files.isDirectory(path);
        long size = 0;
        LocalDateTime modified = LocalDateTime.MIN;
        try {
            if (!directory) {
                size = Files.size(path);
            }
            modified = LocalDateTime.ofInstant(Files.getLastModifiedTime(path).toInstant(), ZoneId.systemDefault());
        } catch (IOException | SecurityException ignored) {
            // оставляем значения по умолчанию - элемент всё равно показываем
        }

        Path name = path.getFileName();

        return new FileInfo(
            name != null ? name.toString() : path.toString(),
            path.toString(),
            directory,
            size,
            modified);
    }

    /**
     * Выбирает каталог для показа: параметр запроса, иначе домашняя папка.
     * <p>
     * {@code user.home} в редких случаях может быть {@code null} или пустым
     * (например, при запуске с {@code -Duser.home=}). Чтобы не уронить приложение
     * на {@code Paths.get(null)}, берём первое непустое значение из цепочки
     * запасных вариантов, а в самом конце - корень файловой системы.
     *
     * @param pathParam путь из запроса (может быть {@code null}/пустым)
     * @return гарантированно непустая строка пути
     */
    private String resolveStartPath(String pathParam) {
        for (String candidate : new String[]{
                pathParam,
                System.getProperty("user.home"),
                System.getProperty("user.dir")}) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate;
            }
        }
        // Крайний случай: ни одно свойство не задано - открываем корень.
        return File.listRoots().length > 0 ? File.listRoots()[0].getPath() : "/";
    }

    private DirectoryListing error(String current, String parent, String message) {
        return new DirectoryListing(current, parent, List.of(), message);
    }
}
