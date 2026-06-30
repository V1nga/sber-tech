package ru.sbertech.filemanager.dto;

import java.util.List;

/**
 * Модель страницы файлового менеджера: то, что контроллер передаёт в представление.
 *
 * @param currentPath абсолютный путь текущего каталога
 * @param parentPath  путь родительского каталога для кнопки "вверх"
 *                    ({@code null}, если текущий каталог - корень)
 * @param files       содержимое каталога; пустой список, если каталог пуст или произошла ошибка
 * @param error       текст ошибки для пользователя ({@code null}, если ошибки нет)
 */
public record DirectoryListing(
    String currentPath,
    String parentPath,
    List<FileInfo> files,
    String error
) {

    /** @return {@code true}, если каталог не удалось прочитать. */
    public boolean hasError() {
        return error != null;
    }

    /** @return {@code true}, если есть родительский каталог (можно подняться выше). */
    public boolean hasParent() {
        return parentPath != null;
    }
}
