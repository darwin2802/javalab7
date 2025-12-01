package task_2_2;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

// Клас, що представляє замовлення
public class Order {

    private static int nextOrderNumber = 1;

    private final int orderNumber;
    private final List<LineItem> lineItems = new ArrayList<>();
    private boolean isDelivered;

    public Order() {
        this.orderNumber = nextOrderNumber;
        nextOrderNumber += 1;
    }

    public static void resetNextOrderNumber() {
        nextOrderNumber = 1;
    }

    public void deliver() {
        this.isDelivered = true;
    }

    public boolean isDelivered() {
        return this.isDelivered;
    }

    public void addLineItem(LineItem aLineItem) {
        this.lineItems.add(aLineItem);
    }

    public List<LineItem> getLineItems() {
        return this.lineItems;
    }

    @Override
    public String toString() {
        return "order " + this.orderNumber + " items: " + this.lineItems.size();
    }

    public double getValue() {
        // Обчислення загальної вартості замовлення за допомогою Stream.sum()
        return this.lineItems.stream()
                // Перетворюємо потік LineItem на потік double (вартість)
                .mapToDouble(LineItem::getValue)
                // Сумуємо всі значення
                .sum();
    }

    public double getMostExpensiveItemValue() {
        //Пошук вартості найдорожчого товару за допомогою Stream.max()
        OptionalDouble max = this.lineItems.stream()
                // Перетворюємо потік LineItem на потік double
                .mapToDouble(LineItem::getValue)
                // Знаходимо максимальне значення
                .max();
        // Повертаємо максимальне значення або 0.0, якщо список порожній
        return max.orElse(0.0);
    }
}