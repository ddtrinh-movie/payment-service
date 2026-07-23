package com.ddtrinh.payment_service.payment.controller;

import com.ddtrinh.payment_service.common.response.ApiResponse;
import com.ddtrinh.payment_service.payment.dto.PaymentRequest;
import com.ddtrinh.payment_service.payment.dto.PaymentResponse;
import com.ddtrinh.payment_service.payment.service.PaymentProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentProcessingService paymentProcessingService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> charge(
            @Valid @RequestBody PaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        PaymentResponse response = paymentProcessingService.process(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(paymentProcessingService.getById(id)));
    }
}
