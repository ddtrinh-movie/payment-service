package com.ddtrinh.payment_service.refund.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class RefundResponse {
    private UUID refundId;
    private UUID paymentId;
    private UUID bookingId;
    private BigDecimal amount;
    private Instant refundedAt;
}
