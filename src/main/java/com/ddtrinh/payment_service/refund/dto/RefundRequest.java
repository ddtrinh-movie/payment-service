package com.ddtrinh.payment_service.refund.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class RefundRequest {

    @NotNull(message = "paymentId must not be null")
    private UUID paymentId;
}
