package ru.sbertech.springcore.id;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Генератор уникальных идентификаторов.
 * <p>
 * В {@link ru.sbertech.springcore.config.AppConfig} класс используется сразу
 * в двух областях видимости, чтобы показать их разницу:
 * <ul>
 *     <li>как {@code prototype} - на каждый запрос создаётся новый экземпляр,
 *         поэтому внутренний счётчик {@link #sequence} у каждого стартует заново;</li>
 *     <li>как {@code singleton} - экземпляр один на всё приложение, счётчик общий
 *         и сохраняется между запросами.</li>
 * </ul>
 * Сам идентификатор гарантированно уникален за счёт случайной части UUID,
 * а префикс берётся из внешнего свойства {@code app.id.prefix}.
 */
public class IdGenerator {

    private final String prefix;
    private final AtomicLong sequence = new AtomicLong(0);

    /**
     * @param prefix префикс идентификатора (из свойства {@code app.id.prefix})
     */
    public IdGenerator(String prefix) {
        this.prefix = prefix;
    }

    /**
     * Возвращает очередной уникальный идентификатор вида
     * {@code PREFIX-<номер в этом экземпляре>-<случайная часть>}.
     *
     * @return новый уникальный идентификатор
     */
    public String nextId() {
        long number = sequence.incrementAndGet();
        String random = UUID.randomUUID().toString().substring(0, 8);

        return "%s-%03d-%s".formatted(prefix, number, random);
    }

    /**
     * Текущее значение счётчика - сколько идентификаторов уже выдал этот экземпляр.
     *
     * @return сколько раз был вызван {@link #nextId()} у этого экземпляра
     */
    public long currentCount() {
        return sequence.get();
    }
}
