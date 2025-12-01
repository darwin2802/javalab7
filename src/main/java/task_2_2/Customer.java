package task_2_2;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

// Клас, що представляє клієнта
public class Customer {

    private final String name;
    private final String city;

    private final List<Order> orders = new ArrayList<>();

    public Customer(String name, String city) {
        this.name = name;
        this.city = city;
    }

    public String getCity() {
        return this.city;
    }

    public String getName() {
        return this.name;
    }

    public List<Order> getOrders() {
        return this.orders;
    }

    public void addOrder(Order anOrder) {
        this.orders.add(anOrder);
    }

    public double getTotalOrderValue() {
        // Обчислення суми вартості всіх замовлень клієнта
        return this.orders.stream()
                // Отримуємо вартість (getValue()) кожного замовлення
                .mapToDouble(Order::getValue)
                .sum();
    }

    public double getMostExpensiveItemValue() {
        // Пошук найдорожчого товару через замовлення клієнта
        OptionalDouble max = this.orders.stream()
                // flatMap: згладжує List<LineItem> з кожного Order в єдиний потік LineItem
                .flatMap(order -> order.getLineItems().stream())
                .mapToDouble(LineItem::getValue)
                .max();
        return max.orElse(0.0);
    }
}