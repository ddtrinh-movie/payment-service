package com.ddtrinh.payment_service.refund.controller;

import com.ddtrinh.payment_service.common.exception.ResourceNotFoundException;
import com.ddtrinh.payment_service.common.response.ApiResponse;
import com.ddtrinh.payment_service.refund.dto.RefundRequest;
import com.ddtrinh.payment_service.refund.dto.RefundResponse;
import com.ddtrinh.payment_service.refund.service.RefundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    public ResponseEntity<ApiResponse<RefundResponse>> refund(
            @Valid @RequestBody RefundRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        RefundResponse response = refundService.refund(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/by-payment/{paymentId}")
    public ResponseEntity<ApiResponse<RefundResponse>> findByPaymentId(@PathVariable UUID paymentId) {
        RefundResponse response = refundService.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("No refund found for payment " + paymentId));
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
