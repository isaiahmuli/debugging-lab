package com.training.debuglab.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.debuglab.common.BusinessRuleException;
import com.training.debuglab.common.InvalidDiscountException;
import com.training.debuglab.common.NotFoundException;
import com.training.debuglab.common.OutOfStockException;
import com.training.debuglab.discount.DiscountCode;
import com.training.debuglab.discount.DiscountCodeRepository;
import com.training.debuglab.discount.DiscountService;
import com.training.debuglab.order.dto.OrderLineRequest;
import com.training.debuglab.order.dto.OrderResponse;
import com.training.debuglab.order.dto.PlaceOrderRequest;
import com.training.debuglab.product.Product;
import com.training.debuglab.product.ProductRepository;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final DiscountService discountService;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        DiscountCodeRepository discountCodeRepository,
                        DiscountService discountService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.discountService = discountService;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        log.debug("Placing order for {} with {} line(s)", request.customerEmail(), request.items().size());
        CustomerOrder order = new CustomerOrder(request.customerEmail(), Instant.now());

        for (OrderLineRequest line : request.items()) {
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> new NotFoundException("Product " + line.productId() + " not found"));
            reserveStock(product, line.quantity());
            order.addItem(product, line.quantity());
        }

        BigDecimal subtotal = order.getItems().stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String code = normalizeCode(request.discountCode());
        BigDecimal discount = BigDecimal.ZERO;
        if (!code.isEmpty()) {
            DiscountCode discountCode = discountCodeRepository.findById(code)
                    .orElseThrow(() -> new InvalidDiscountException("Unknown discount code: " + code));
            discount = discountService.calculateDiscount(subtotal, discountCode);
            order.setDiscountCode(code);
        }

        order.applyTotals(subtotal, discount);
        CustomerOrder saved = orderRepository.save(order);
        log.info("Order {} placed: subtotal={} discount={} total={}",
                saved.getId(), saved.getSubtotal(), saved.getDiscount(), saved.getTotal());
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        CustomerOrder order = findOrder(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("Order " + id + " is already cancelled");
        }
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
        }
        order.cancel();
        log.info("Order {} cancelled", id);
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return OrderResponse.from(findOrder(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        return orderRepository.findAll(Sort.by("id")).stream()
                .map(OrderResponse::from)
                .toList();
    }

    private void reserveStock(Product product, int quantity) {
        if (product.getStock() > quantity) {
            product.decreaseStock(quantity);
            return;
        }
        throw new OutOfStockException(product.getName(), product.getStock(), quantity);
    }

    private String normalizeCode(String rawCode) {
        return rawCode.trim().toUpperCase();
    }

    private CustomerOrder findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }
}
