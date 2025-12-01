package task_2_2;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

// Клас, що представляє компанію
public class Company {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();
    private Supplier[] suppliers = new Supplier[0];

    public Company(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void addCustomer(Customer aCustomer) {
        this.customers.add(aCustomer);
    }

    public List<Customer> getCustomers() {
        return this.customers;
    }

    public List<Order> getOrders() {
        //Замінено цикл for на Stream API та flatMap
        return this.customers.stream()
                // flatMap збирає всі замовлення від усіх клієнтів в єдиний List<Order>
                .flatMap(customer -> customer.getOrders().stream())
                .collect(Collectors.toList());
    }

    public Customer getMostRecentCustomer() {
        return this.customers.get(customers.size()-1);
    }

    public void addSupplier(Supplier supplier) {
        // Цей метод використовує підхід з масивами
        final Supplier[] currentSuppliers = this.suppliers;
        this.suppliers = new Supplier[currentSuppliers.length + 1];
        System.arraycopy(currentSuppliers, 0, this.suppliers, 0, currentSuppliers.length);
        this.suppliers[this.suppliers.length - 1] = supplier;
    }

    public Supplier[] getSuppliers() {
        return this.suppliers;
    }

    public Customer getCustomerNamed(String name) {
        // Гнучкий пошук клієнта за частиною імені, ігноруючи регістр
        final String query = name.toLowerCase();

        Optional<Customer> result = this.customers.stream()
                // Фільтрація: перевіряємо, чи повне ім'я містить рядок запиту
                .filter(customer -> customer.getName().toLowerCase().contains(query))
                .findFirst();

        return result.orElse(null); // Повертаємо знайденого клієнта або null
    }
}