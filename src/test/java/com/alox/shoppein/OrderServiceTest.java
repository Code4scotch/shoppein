package com.alox.shoppein;

import com.alox.shoppein.domain.OrderStatus;
import com.alox.shoppein.dto.OrderDto;
import com.alox.shoppein.exceptions.ProductNotFoundException;
import com.alox.shoppein.requestobject.CreateOrderRequest;
import com.alox.shoppein.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Testcontainers
class OrderServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("shoppein")
            .withUsername("shoppein")
            .withPassword("secret");

    @Autowired
    private OrderService orderService;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Test
    void createOrderShouldSaveSuccessfully() throws ProductNotFoundException {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(123L)
                .items(List.of(
                        CreateOrderRequest.OrderItemRequest.builder()
                                .productId(1L)
                                .quantity(2)
                                .build()
                ))
                .build();

        OrderDto result = orderService.createOrder(request);

        assertThat(result.getTotalAmount()).isGreaterThan(BigDecimal.ZERO);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
    }
}
