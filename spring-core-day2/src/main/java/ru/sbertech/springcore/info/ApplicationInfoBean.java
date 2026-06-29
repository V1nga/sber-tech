package ru.sbertech.springcore.info;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Singleton-бин с информацией о приложении (область видимости по умолчанию).
 * <p>
 * Закрывает первую часть домашнего задания: при инициализации загружает данные
 * из {@code application.properties} и выводит их в консоль.
 * <p>
 * Демонстрирует сразу два способа доступа к внешним свойствам:
 * <ul>
 *     <li>{@link Value} - внедрение значений напрямую в поля;</li>
 *     <li>{@link Environment} - программное чтение свойств (в т.ч. из
 *         дополнительного {@code extra.properties}, подключённого через
 *         {@code @PropertySource}).</li>
 * </ul>
 * Метод {@link #init()} помечен {@link PostConstruct} и вызывается после
 * внедрения зависимостей, {@link #destroy()} - {@link PreDestroy}, вызывается
 * при закрытии контекста.
 */
@Component
public class ApplicationInfoBean {

    @Value("${app.name}")
    private String name;

    @Value("${app.version}")
    private String version;

    @Value("${app.author}")
    private String author;

    @Value("${app.environment}")
    private String environment;

    private final Environment env;

    /**
     * @param env окружение Spring для программного чтения свойств
     */
    public ApplicationInfoBean(Environment env) {
        this.env = env;
    }

    /**
     * Загружает данные из properties и выводит их сразу после создания бина.
     */
    @PostConstruct
    public void init() {
        System.out.println("=== ApplicationInfoBean: @PostConstruct - свойства загружены ===");
        System.out.println("Название приложения: " + name);
        System.out.println("Версия: " + version);
        System.out.println("Автор: " + author);
        System.out.println("Окружение: " + environment);

        // Свойства из дополнительного источника читаем через Environment
        System.out.println("Команда: " + env.getProperty("app.team"));
        System.out.println("День курса: " + env.getProperty("app.day"));
        System.out.println("===============================================================");
    }

    /**
     * Вызывается при закрытии контекста - наглядно показывает конец жизненного цикла.
     */
    @PreDestroy
    public void destroy() {
        System.out.println("ApplicationInfoBean: @PreDestroy - бин '" + name + "' уничтожается");
    }
}
