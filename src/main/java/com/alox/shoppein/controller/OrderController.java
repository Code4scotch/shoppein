package com.alox.shoppein.controller;

import com.alox.shoppein.dto.OrderDto;
import com.alox.shoppein.exceptions.ProductNotFoundException;
import com.alox.shoppein.requestobject.CreateOrderRequest;
import com.alox.shoppein.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/shoppein/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/create")
    @ResponseStatus(CREATED)
    public OrderDto createOrder(@Valid @RequestBody CreateOrderRequest request) throws ProductNotFoundException {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
}

