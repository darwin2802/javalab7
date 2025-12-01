package task_3_1;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BestPriceFinder {

    // Функція, що виконує фінальний розрахунок ціни
    private static final Function<ProductPrice, ProductPrice> FINALPRICER = price->{price.calculateFinalPrice();return price;};

    public static List<ProductPrice> findPricesSequential(List<Shop> shops, String product) {
        // [послідовний підхід] Виконується на одному потоці. Час = Сума T_i
        Function<Shop, ProductPrice> shopPricer = shop -> new ProductPrice (shop.getName(), shop.getPrice(product), 0.08, 0.05);
        return shops.stream()
                .map(
                        shopPricer.andThen(FINALPRICER::apply)
                )
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesParallel(List<Shop> shops, String product) {
        // [паралельний підхід] Використовує ForkJoinPool. Час залежить від кількості ядер.
        Function<Shop, ProductPrice> shopPricer = shop -> new ProductPrice (shop.getName(), shop.getPrice(product), 0.08, 0.05);
        return shops.parallelStream()
                .map(shopPricer.andThen(FINALPRICER::apply))
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesFuture(List<Shop> shops, String product) {
        // [асинхронний підхід] Використовує один Executor для всіх етапів
        Executor executor = Executors.newFixedThreadPool(shops.size(), new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            }
        });

        List<CompletableFuture<ProductPrice>> priceFutures =
                shops.stream()
                        .map(shop -> CompletableFuture
                                .supplyAsync(() -> new ProductPrice (shop.getName(), shop.getPrice(product), 0.08, 0.05), executor)
                                .thenApply(FINALPRICER::apply)) // thenApply використовує той самий Executor
                        .collect(Collectors.toList());

        List<ProductPrice> prices = priceFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        return prices;
    }


    public static List<ProductPrice> findPricesFutureAsync(List<Shop> shops, String product) {
        // [фінвльна імплементація] Використовує два спеціалізовані пули для оптимізації

        // Executor для I/O операцій (блокуючий getPrice)
        Executor executorPrice = Executors.newFixedThreadPool(shops.size(), new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            }
        });

        // Executor для CPU операцій (calculateFinalPrice)
        Executor executorFinalPrice = Executors.newFixedThreadPool(shops.size(), new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r);
                t.setDaemon(true);
                return t;
            }
        });

        List<CompletableFuture<ProductPrice>> priceFutures =
                shops.stream()
                        .map(shop -> CompletableFuture
                                // supplyAsync: отримує ціну, використовуючи I/O-пул
                                .supplyAsync(() -> new ProductPrice (shop.getName(), shop.getPrice(product), 0.08, 0.05), executorPrice)
                                // thenApplyAsync: розраховує фінальну ціну, використовуючи CPU-пул
                                .thenApplyAsync(FINALPRICER::apply, executorFinalPrice))
                        .collect(Collectors.toList());

        // Збір результатів
        List<ProductPrice> prices = priceFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        return prices;
    }
}