package com.ddtrinh.payment_service.refund.repository;

import com.ddtrinh.payment_service.refund.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
    boolean existsByPaymentId(UUID paymentId);

    Optional<Refund> findByIdempotencyKey(String idempotencyKey);

    Optional<Refund> findByPaymentId(UUID paymentId);
}
