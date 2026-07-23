package com.ddtrinh.payment_service.payment.service;

import com.ddtrinh.payment_service.common.exception.ConflictException;
import com.ddtrinh.payment_service.common.exception.ResourceNotFoundException;
import com.ddtrinh.payment_service.payment.dto.PaymentRequest;
import com.ddtrinh.payment_service.payment.dto.PaymentResponse;
import com.ddtrinh.payment_service.payment.dto.PaymentStatus;
import com.ddtrinh.payment_service.payment.entity.Payment;
import com.ddtrinh.payment_service.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    public static final BigDecimal DECLINE_TRIGGER_AMOUNT = new BigDecimal("13.00");

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse process(PaymentRequest request, String idempotencyKey) {
        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return replayOrReject(existing.get(), request, idempotencyKey);
        }

        PaymentStatus status = request.getAmount().compareTo(DECLINE_TRIGGER_AMOUNT) == 0
                ? PaymentStatus.DECLINED
                : PaymentStatus.SUCCEEDED;

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setStatus(status);
        payment.setIdempotencyKey(idempotencyKey);

        Payment saved;
        try {
            saved = paymentRepository.saveAndFlush(payment);
        } catch (DataIntegrityViolationException e) {
            Payment winner = paymentRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> e);
            return replayOrReject(winner, request, idempotencyKey);
        }

        return toResponse(saved);
    }

    public PaymentResponse getById(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        return toResponse(payment);
    }

    public PaymentResponse replayOrReject(Payment existing, PaymentRequest request, String idempotencyKey) {
        boolean sameRequest = existing.getBookingId().equals(request.getBookingId()) && existing.getAmount().compareTo(request.getAmount()) == 0;

        if (!sameRequest) {
            throw new ConflictException(
                    "Idempotency key " + idempotencyKey + " was already used with different request parameters");
        }
        return toResponse(existing);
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
