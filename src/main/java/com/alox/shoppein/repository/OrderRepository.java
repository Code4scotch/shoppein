package com.alox.shoppein.repository;


import com.alox.shoppein.domain.Order;
import com.alox.shoppein.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Custom queries for shoppein use cases
    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);
}
