package com.training.debuglab.report;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.debuglab.order.CustomerOrder;
import com.training.debuglab.order.OrderItem;
import com.training.debuglab.order.OrderRepository;
import com.training.debuglab.order.OrderStatus;

@Service
public class ReportService {

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public RevenueReport revenueReport() {
        List<CustomerOrder> placedOrders = orderRepository.findByStatus(OrderStatus.PLACED);

        BigDecimal totalRevenue = placedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getUnitPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Integer> unitsSold = placedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(OrderItem::getProductName, TreeMap::new,
                        Collectors.summingInt(OrderItem::getQuantity)));

        return new RevenueReport(placedOrders.size(), totalRevenue, unitsSold);
    }
}
