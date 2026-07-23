package com.ddtrinh.payment_service.payment.service;

import com.ddtrinh.payment_service.common.exception.ResourceNotFoundException;
import com.ddtrinh.payment_service.payment.dto.PaymentRequest;
import com.ddtrinh.payment_service.payment.dto.PaymentResponse;
import com.ddtrinh.payment_service.payment.dto.PaymentStatus;
import com.ddtrinh.payment_service.payment.entity.Payment;
import com.ddtrinh.payment_service.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    public static final BigDecimal DECLINE_TRIGGER_AMOUNT = new BigDecimal("13.00");

    private final PaymentRepository paymentRepository;

    public PaymentResponse process(PaymentRequest request) {
        PaymentStatus status = request.getAmount().compareTo(DECLINE_TRIGGER_AMOUNT) == 0
                ? PaymentStatus.DECLINED
                : PaymentStatus.SUCCEEDED;

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setStatus(status);

        Payment saved = paymentRepository.saveAndFlush(payment);

        return toResponse(saved);
    }

    public PaymentResponse getById(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getCreatedAt());
    }
}
