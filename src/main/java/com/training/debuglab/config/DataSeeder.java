package com.training.debuglab.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.training.debuglab.discount.DiscountCode;
import com.training.debuglab.discount.DiscountCodeRepository;
import com.training.debuglab.order.CustomerOrder;
import com.training.debuglab.order.OrderItem;
import com.training.debuglab.order.OrderRepository;
import com.training.debuglab.product.Product;
import com.training.debuglab.product.ProductRepository;

/**
 * Loads demo data on startup (only when the database is empty).
 * Product ids: 1 Keyboard, 2 Mouse, 3 Monitor, 4 USB-C Hub, 5 HDMI Cable.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final int HISTORIC_ORDERS = 20;

    private final ProductRepository productRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final OrderRepository orderRepository;
    private final String datasourceUrl;

    public DataSeeder(ProductRepository productRepository,
                      DiscountCodeRepository discountCodeRepository,
                      OrderRepository orderRepository,
                      @Value("${spring.datasource.url}") String datasourceUrl) {
        this.productRepository = productRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.orderRepository = orderRepository;
        this.datasourceUrl = datasourceUrl;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Using database: {}", datasourceUrl);
        if (productRepository.count() > 0) {
            log.info("Database already has data, skipping seed");
            return;
        }

        List<Product> products = productRepository.saveAll(List.of(
                new Product("KB-001", "Mechanical Keyboard", new BigDecimal("4500.00"), 10),
                new Product("MS-002", "Wireless Mouse", new BigDecimal("1500.00"), 25),
                new Product("MN-003", "27-inch Monitor", new BigDecimal("32000.00"), 3),
                new Product("HB-004", "USB-C Hub", new BigDecimal("2800.00"), 1),
                new Product("CB-005", "HDMI Cable", new BigDecimal("600.00"), 50)));

        discountCodeRepository.saveAll(List.of(
                new DiscountCode("SAVE10", 10, true),
                new DiscountCode("WELCOME25", 25, true),
                new DiscountCode("BLACKFRIDAY50", 50, false)));

        seedOrderHistory(products);

        log.info("Seeded {} products, 3 discount codes and {} historic orders. Try GET http://localhost:8088/api/products",
                products.size(), HISTORIC_ORDERS);
    }

    private void seedOrderHistory(List<Product> products) {
        Instant start = Instant.parse("2026-11-01T08:00:00Z");
        for (int i = 1; i <= HISTORIC_ORDERS; i++) {
            CustomerOrder order = new CustomerOrder("customer" + i + "@example.com", start.plus(i, ChronoUnit.DAYS));

            Product first = products.get(i % products.size());
            order.addItem(first, 1 + (i % 3));

            if (i % 2 == 0) {
                Product second = products.get((i + 2) % products.size());
                order.addItem(second, 1 + (i % 4));
            }

            BigDecimal subtotal = order.getItems().stream()
                    .map(OrderItem::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            order.applyTotals(subtotal, BigDecimal.ZERO);

            if (i % 7 == 0) {
                order.cancel();
            }
            orderRepository.save(order);
        }
    }
}
