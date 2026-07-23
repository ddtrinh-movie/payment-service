package com.ddtrinh.payment_service.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class PaymentRequest {

    @NotNull
    private UUID bookingId;

    @NotNull
    @Positive
    private BigDecimal amount;
}
