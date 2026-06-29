package ru.sbertech.springcore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Scope;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import ru.sbertech.springcore.id.IdGenerator;

/**
 * JavaConfig-конфигурация контекста.
 * <p>
 * Демонстрирует две темы Дня 2:
 * <ul>
 *     <li>{@link PropertySource} - подключение дополнительного файла свойств
 *         {@code extra.properties} вручную (в дополнение к тому, что Spring Boot
 *         сам читает {@code application.properties});</li>
 *     <li>создание двух бинов {@link IdGenerator} через {@link Bean} с разными
 *         областями видимости - {@code prototype} и {@code singleton}, чтобы
 *         наглядно сравнить их поведение.</li>
 * </ul>
 */
@Configuration
@PropertySource("classpath:extra.properties")
public class AppConfig {

    /**
     * Prototype-бин генератора идентификаторов, объявленный "руками" через {@code @Bean}.
     * <p>
     * Для каждого запроса из контекста Spring создаёт новый экземпляр, поэтому
     * счётчик внутри каждого экземпляра начинается заново - именно это и
     * демонстрирует разницу с singleton.
     *
     * @param idPrefix префикс идентификатора из свойства {@code app.id.prefix}
     * @return новый экземпляр {@link IdGenerator}
     */
    @Bean
    @Primary
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public IdGenerator idGenerator(@Value("${app.id.prefix}") String idPrefix) {
        return new IdGenerator(idPrefix);
    }

    /**
     * Singleton-бин того же генератора - один экземпляр на всё приложение.
     * <p>
     * В отличие от prototype, счётчик здесь общий и сохраняется между запросами.
     *
     * @param idPrefix префикс идентификатора из свойства {@code app.id.prefix}
     * @return единственный на приложение экземпляр {@link IdGenerator}
     */
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public IdGenerator singletonIdGenerator(@Value("${app.id.prefix}") String idPrefix) {
        return new IdGenerator(idPrefix);
    }
}
