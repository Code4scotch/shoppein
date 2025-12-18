package com.alox.shoppein.service;

import com.alox.shoppein.domain.Order;
import com.alox.shoppein.domain.OrderItem;
import com.alox.shoppein.domain.OrderStatus;
import com.alox.shoppein.domain.Product;
import com.alox.shoppein.dto.OrderDto;
import com.alox.shoppein.dto.OrderItemDto;
import com.alox.shoppein.exceptions.ProductNotFoundException;
import com.alox.shoppein.repository.OrderRepository;
import com.alox.shoppein.repository.ProductRepository;
import com.alox.shoppein.requestobject.CreateOrderRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;  // For stock/price checks

    public OrderDto createOrder(CreateOrderRequest request) throws ProductNotFoundException {
        // 1. Validate products & calculate total
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException());

            if (product.getStock() < itemReq.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }

            OrderItem item = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .price(product.getPrice())
                    .quantity(itemReq.getQuantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
                    .build();
            items.add(item);
            total = total.add(item.getTotalPrice());
        }

        // 2. Create order
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .items(items)
                .totalAmount(total)
                .status(OrderStatus.PENDING)
                .build();

        // 3. Save & set bidirectional relationship
        Order saved = orderRepository.save(order);
        for (OrderItem item : items) {
            item.setOrder(saved);
        }

        // 4. TODO: Emit Kafka event "order.created"
        return mapToDto(saved);
    }

    private OrderDto mapToDto(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .items(order.getItems().stream()
                        .map(this::mapItemToDto)
                        .collect(Collectors.toList()))
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemDto mapItemToDto(OrderItem item) {
        return OrderItemDto.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .totalPrice(item.getTotalPrice())
                .build();
    }

    public OrderDto getOrderById(Long id) {
        return OrderDto.builder()
                .id(id)
                .build();
    }
}
