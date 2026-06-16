package ir.varse.criteriasample.config;

import ir.varse.criteriasample.entity.Customer;
import ir.varse.criteriasample.entity.CustomerStatus;
import ir.varse.criteriasample.entity.Order;
import ir.varse.criteriasample.entity.OrderStatus;
import ir.varse.criteriasample.repository.CustomerRepository;
import ir.varse.criteriasample.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int CUSTOMER_COUNT = 20;
    private static final int ORDER_COUNT = 100;

    private static final String[] FIRST_NAMES = {
            "Ali", "Sara", "Reza", "Mina", "Hassan", "Leila", "Omid", "Nazanin",
            "Kaveh", "Shirin", "Babak", "Maryam", "Arash", "Parisa", "Hamed",
            "Yasaman", "Pooya", "Niloofar", "Saeed", "Golnar"
    };

    private static final String[] LAST_NAMES = {
            "Ahmadi", "Hosseini", "Karimi", "Mohammadi", "Rezaei", "Tehrani",
            "Sadeghi", "Bahrami", "Jafari", "Norouzi"
    };

    private static final String[] CITIES = {
            "Tehran", "Shiraz", "Isfahan", "Mashhad", "Tabriz", "Yazd", "Karaj", "Qom"
    };

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    private final Random random = new Random(42);

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            log.info("Sample data already present, skipping initialization.");
            return;
        }

        List<Customer> customers = seedCustomers();
        seedOrders(customers);

        log.info("Seeded {} customers and {} orders.", CUSTOMER_COUNT, ORDER_COUNT);
    }

    private List<Customer> seedCustomers() {
        List<Customer> customers = new ArrayList<>(CUSTOMER_COUNT);

        for (int i = 0; i < CUSTOMER_COUNT; i++) {
            Customer customer = Customer.builder()
                    .firstName(FIRST_NAMES[i % FIRST_NAMES.length])
                    .lastName(LAST_NAMES[random.nextInt(LAST_NAMES.length)])
                    .mobile(randomMobile())
                    .city(CITIES[random.nextInt(CITIES.length)])
                    .status(random.nextInt(100) < 70 ? CustomerStatus.ACTIVE : CustomerStatus.INACTIVE)
                    .build();
            customers.add(customer);
        }

        return customerRepository.saveAll(customers);
    }

    private void seedOrders(List<Customer> customers) {
        OrderStatus[] orderStatuses = OrderStatus.values();
        List<Order> orders = new ArrayList<>(ORDER_COUNT);

        for (int i = 0; i < ORDER_COUNT; i++) {
            Customer customer = customers.get(random.nextInt(customers.size()));

            BigDecimal amount = BigDecimal.valueOf(10 + random.nextDouble() * 5000)
                    .setScale(2, RoundingMode.HALF_UP);

            LocalDateTime createdAt = LocalDateTime.now()
                    .minusDays(random.nextInt(120))
                    .minusHours(random.nextInt(24))
                    .minusMinutes(random.nextInt(60));

            Order order = Order.builder()
                    .amount(amount)
                    .createdAt(createdAt)
                    .status(orderStatuses[random.nextInt(orderStatuses.length)])
                    .customer(customer)
                    .build();
            orders.add(order);
        }

        orderRepository.saveAll(orders);
    }

    private String randomMobile() {
        StringBuilder sb = new StringBuilder("09");
        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}