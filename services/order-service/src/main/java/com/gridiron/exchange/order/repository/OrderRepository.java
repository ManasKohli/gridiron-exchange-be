package com.gridiron.exchange.order.repository;

import com.gridiron.exchange.order.model.Order;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {

  Optional<Order> findByAccountIdAndIdempotencyKey(String accountId, String idempotencyKey);
}
