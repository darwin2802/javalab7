import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class Main {

    // Інтерфейс для лямбда-виразу, що повертає значення (потрібен для timeMeasure)
    interface RunnableWithReturn<T> {
        T run();
    }

    // Допоміжний метод для Task 3.1 (для вимірювання часу та виводу результатів)
    private static List<task_3_1.ProductPrice> timeMeasure(String method, RunnableWithReturn<List<task_3_1.ProductPrice>> runnable) {
        long start = System.nanoTime();
        List<task_3_1.ProductPrice> result = runnable.run();
        long duration = (System.nanoTime() - start);
        System.out.printf("  %s: %d мс\n", method, TimeUnit.NANOSECONDS.toMillis(duration));
        return result;
    }

    public static void main(String[] args) {

        System.out.println("==================================================");
        System.out.println("            ПЕРЕВІРКА ЗАВДАНЬ        ");
        System.out.println("==================================================");

        Scanner scanner = new Scanner(System.in);

        // -----------------------------------------------------------------
        // 1.1: AbbrivationBuilder
        // -----------------------------------------------------------------
        System.out.println("\n--- 1.1: AbbrivationBuilder ---");
        System.out.print("Введіть рядок слів: ");
        String inputLine1 = scanner.nextLine();

        List<String> words = Arrays.asList(inputLine1.split("\\s+"));
        String abbr = task_1_1.AbbrivationBuilder.build(words);
        System.out.println("Оригінальний список слів: " + words);
        System.out.println("Результат (Абревіатура): " + abbr );

        // -----------------------------------------------------------------
        // 1.2: Factorial
        // -----------------------------------------------------------------
        System.out.println("\n--- 1.2: Factorial ---");
        long number = 0;

        while (true) {
            System.out.print("Введіть невід'ємне число для факторіалу: ");
            if (scanner.hasNextLong()) {
                number = scanner.nextLong();
                if (number >= 0) break;
                System.out.println("Число має бути невід'ємним.");
            } else {
                System.out.println("Це не є дійсним числом.");
                scanner.next();
            }
        }

        try {
            long fact = task_1_2.Factorial.factorial(number);
            System.out.println("Результат (Факторіал " + number + "!): " + fact);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
        scanner.nextLine();

        // -----------------------------------------------------------------
        // 2.1: DeveloperService
        // -----------------------------------------------------------------
        System.out.println("\n--- 2.1: DeveloperService ---");
        System.out.print("Скільки розробників ви хочете додати? ");
        int numDevs = 0;
        if (scanner.hasNextInt()) {
            numDevs = scanner.nextInt();
        }
        scanner.nextLine();

        List<task_2_1.Developer> team = new ArrayList<>();
        for (int i = 0; i < numDevs; i++) {
            System.out.print("  Ім'я розробника " + (i + 1) + ": ");
            String devName = scanner.nextLine();
            task_2_1.Developer dev = new task_2_1.Developer(devName);

            System.out.print("  Мови (через кому, наприклад Java,Python,C): ");
            String languagesInput = scanner.nextLine();
            List<String> languagesList = Arrays.stream(languagesInput.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            languagesList.forEach(dev::add);
            team.add(dev);
        }

        List<String> languages = task_2_1.DeveloperService.getLanguages(team);
        System.out.println("Унікальні мови команди: " + languages);


        // -----------------------------------------------------------------
        // 2.2: Company, Customer, Order
        // -----------------------------------------------------------------
        System.out.println("\n--- 2.2: Company (Пошук клієнта) ---");

        task_2_2.LineItem item1 = new task_2_2.LineItem("Laptop", 1200.0);
        task_2_2.LineItem item2 = new task_2_2.LineItem("Mouse", 25.0);
        task_2_2.Order order1 = new task_2_2.Order();
        order1.addLineItem(item1);
        order1.addLineItem(item2);

        task_2_2.Customer custA = new task_2_2.Customer("Alina", "Kyiv");
        custA.addOrder(order1);

        task_2_2.Customer custB = new task_2_2.Customer("Darina", "Vinnitsya");

        task_2_2.Company company = new task_2_2.Company("TechCorp");
        company.addCustomer(custA);
        company.addCustomer(custB);

        System.out.println("  Наявні клієнти: Alina, Darina");
        System.out.print("Введіть ім'я клієнта для пошуку: ");
        String searchName = scanner.nextLine();

        task_2_2.Customer foundCustomer = company.getCustomerNamed(searchName);

        if (foundCustomer != null) {
            System.out.println("Результат пошуку: Знайдено клієнта " + foundCustomer.getName() + " з міста " + foundCustomer.getCity());
            System.out.println("  Загальна вартість його замовлень: " + foundCustomer.getTotalOrderValue());
        } else {
            System.out.println("Клієнт з іменем, що містить '" + searchName + "', не знайдений.");
        }


        // -----------------------------------------------------------------
        // 3.1: BestPriceFinder
        // -----------------------------------------------------------------
        System.out.println("\n--- 3.1: BestPriceFinder ---");

        List<task_3_1.Shop> shops = Arrays.asList(
                new task_3_1.Shop("Shop A"),
                new task_3_1.Shop("Shop B"),
                new task_3_1.Shop("Shop C"),
                new task_3_1.Shop("Shop D"),
                new task_3_1.Shop("Shop E")
        );

        System.out.println("  Пошук буде проводитися по " + shops.size() + " магазинах.");
        System.out.println("  Рекомендовані продукти для тестування: Laptop, Monitor, Headphone, Mouse");
        System.out.print("Введіть назву продукту для пошуку цін: ");
        String productName = scanner.nextLine();

        // 1. Послідовний запуск (Очікується час близько 5000 мс)
        List<task_3_1.ProductPrice> sequentialPrices = timeMeasure("Послідовний запуск", () ->
                task_3_1.BestPriceFinder.findPricesSequential(shops, productName)
        );
        System.out.println("  Результати (послідовно): " + sequentialPrices);


        // 2. Асинхронний запуск (Очікується час близько 1000-1500 мс)
        List<task_3_1.ProductPrice> asyncPrices = timeMeasure("Асинхронний запуск", () ->
                task_3_1.BestPriceFinder.findPricesFutureAsync(shops, productName)
        );
        System.out.println("  Результати (асинхронно): " + asyncPrices);

        System.out.println("==================================================");

        scanner.close();
    }
}