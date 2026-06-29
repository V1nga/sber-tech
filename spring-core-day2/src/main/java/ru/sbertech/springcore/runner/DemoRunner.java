package ru.sbertech.springcore.runner;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.sbertech.springcore.id.IdGenerator;

/**
 * Демонстрационный сценарий, который Spring Boot запускает после старта контекста.
 * <p>
 * Показывает разницу областей видимости:
 * <ul>
 *     <li>prototype ({@code idGenerator}) - новый экземпляр на каждый запрос,
 *         счётчик у каждого свой и стартует заново;</li>
 *     <li>singleton ({@code singletonIdGenerator}, а также сам {@code DemoRunner}
 *         и {@code ApplicationInfoBean}) - один экземпляр на приложение, счётчик
 *         общий и сохраняется между запросами.</li>
 * </ul>
 * Чтобы получать <b>новый</b> prototype-экземпляр в нужный момент, внедряем не
 * сам бин, а {@link ObjectProvider} - фабрику, у которой каждый вызов
 * {@code getObject()} возвращает свежий экземпляр. Singleton внедряем напрямую
 * по имени через {@link Qualifier}.
 */
@Component
public class DemoRunner implements CommandLineRunner {

    private final ObjectProvider<IdGenerator> idGeneratorProvider;
    private final IdGenerator singletonIdGenerator;

    /**
     * @param idGeneratorProvider провайдер prototype-бина {@link IdGenerator}
     * @param singletonIdGenerator singleton-экземпляр {@link IdGenerator}
     */
    public DemoRunner(ObjectProvider<IdGenerator> idGeneratorProvider, @Qualifier("singletonIdGenerator") IdGenerator singletonIdGenerator) {
        this.idGeneratorProvider = idGeneratorProvider;
        this.singletonIdGenerator = singletonIdGenerator;
    }

    @Override
    public void run(String... args) throws InterruptedException {
        demoPrototype();
        demoSingleton();
    }

    /**
     * Prototype: каждый {@code getObject()} - НОВЫЙ экземпляр, счётчик стартует заново.
     */
    private void demoPrototype() {
        System.out.println();
        System.out.println("=== DemoRunner: prototype-генератор идентификаторов ===");

        IdGenerator first = idGeneratorProvider.getObject();
        IdGenerator second = idGeneratorProvider.getObject();

        System.out.println("Это разные экземпляры prototype-бина: " + (first != second));

        System.out.println("Идентификаторы из первого экземпляра:");
        System.out.println("  " + first.nextId());
        System.out.println("  " + first.nextId());
        System.out.println("  " + first.nextId());

        System.out.println("Идентификаторы из второго экземпляра (счётчик начался заново):");
        System.out.println("  " + second.nextId());
        System.out.println("  " + second.nextId());

        System.out.println("=======================================================");
    }

    /**
     * Singleton: один экземпляр на всё приложение, счётчик общий.
     * <p>
     * Несколько потоков одновременно вызывают {@link IdGenerator#nextId()}, после чего
     * итоговый счётчик сверяется с общим числом вызовов.
     */
    private void demoSingleton() throws InterruptedException {
        System.out.println();
        System.out.println("=== DemoRunner: singleton-генератор с общим счётчиком ===");

        IdGenerator again = idGeneratorProvider.getObject();
        System.out.println("Из контекста всегда возвращается тот же singleton-экземпляр: "
                + (again != singletonIdGenerator) + " <- prototype != singleton, это разные бины");

        final int threads = 8;
        final int callsPerThread = 1000;
        final int expected = threads * callsPerThread;

        Thread[] workers = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int c = 0; c < callsPerThread; c++) {
                    singletonIdGenerator.nextId();
                }
            });
        }
        for (Thread w : workers) {
            w.start();
        }
        for (Thread w : workers) {
            w.join();
        }

        long actual = singletonIdGenerator.currentCount();
        System.out.println(threads + " потоков сделали по " + callsPerThread + " вызовов nextId()");
        System.out.println("Ожидаем счётчик: " + expected + ", получили: " + actual);
        System.out.println("Счётчик сошёлся: " + (actual == expected));

        System.out.println("======================================================================");
    }
}
