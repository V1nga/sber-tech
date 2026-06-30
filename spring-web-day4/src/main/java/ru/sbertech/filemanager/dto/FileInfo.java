package ru.sbertech.filemanager.dto;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * DTO одной записи каталога - файла или вложенной папки.
 *
 * @param name         имя файла или папки
 * @param path         абсолютный путь (используется для ссылки-перехода в подкаталог)
 * @param directory    {@code true}, если это каталог
 * @param size         размер в байтах (для каталогов не имеет смысла, см. {@link #readableSize()})
 * @param lastModified дата и время последнего изменения
 */
public record FileInfo(
    String name,
    String path,
    boolean directory,
    long size,
    LocalDateTime lastModified
) {

    /**
     * Человекочитаемый размер. Для каталогов возвращает метку {@code <DIR>},
     * для файлов - размер в B/KB/MB/GB.
     *
     * @return строковое представление размера для вывода в таблице
     */
    public String readableSize() {
        if (directory) {
            return "<DIR>";
        }
        if (size < 1024) {
            return size + " B";
        }

        double value = size / 1024.0;
        for (String unit : new String[]{"KB", "MB", "GB", "TB"}) {
            if (value < 1024 || unit.equals("TB")) {
                return String.format(Locale.ROOT, "%.1f %s", value, unit);
            }
            value /= 1024.0;
        }

        return size + " B";
    }
}
