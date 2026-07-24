package com.ddtrinh.payment_service.refund.service;

import com.ddtrinh.payment_service.common.exception.ConflictException;
import com.ddtrinh.payment_service.common.exception.ResourceNotFoundException;
import com.ddtrinh.payment_service.payment.dto.PaymentStatus;
import com.ddtrinh.payment_service.payment.entity.Payment;
import com.ddtrinh.payment_service.payment.repository.PaymentRepository;
import com.ddtrinh.payment_service.refund.dto.RefundRequest;
import com.ddtrinh.payment_service.refund.dto.RefundResponse;
import com.ddtrinh.payment_service.refund.entity.Refund;
import com.ddtrinh.payment_service.refund.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    @Transactional
    public RefundResponse refund(RefundRequest request, String idempotencyKey) {
        Optional<Refund> existing = refundRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return replayOrReject(existing.get(), request, idempotencyKey);
        }

        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with id: " + request.getPaymentId()
                ));

        if (payment.getStatus() != PaymentStatus.SUCCEEDED) {
            throw new ConflictException(
                    "Only a successful payment can be refunded, current status: " + payment.getStatus()
            );
        }

        if (refundRepository.existsByPaymentId(payment.getId())) {
            throw new ConflictException("Payment " + payment.getId() + " has already been refunded");
        }

        Refund refund = new Refund();
        refund.setPaymentId(payment.getId());
        refund.setBookingId(payment.getBookingId());
        refund.setAmount(payment.getAmount());
        refund.setIdempotencyKey(idempotencyKey);

        Refund saved;
        try {
            saved = refundRepository.saveAndFlush(refund);
        } catch (DataIntegrityViolationException e) {
            Refund winner = refundRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
            if (winner == null) {
                throw new ConflictException("Payment " + payment.getId() + " has already been refunded");
            }
            return replayOrReject(winner, request, idempotencyKey);
        }

        return toResponse(saved);
    }

    private RefundResponse replayOrReject(Refund existing, RefundRequest request, String idempotencyKey) {
        if (!existing.getPaymentId().equals(request.getPaymentId())) {
            throw new ConflictException(
                    "Idempotency key " + idempotencyKey + " was already used with a different paymentId");
        }
        return toResponse(existing);
    }

    public Optional<RefundResponse> findByPaymentId(UUID paymentId) {
        return refundRepository.findByPaymentId(paymentId).map(this::toResponse);
    }

    private RefundResponse toResponse(Refund refund) {
        return new RefundResponse(
                refund.getId(), refund.getPaymentId(), refund.getBookingId(), refund.getAmount(),
                refund.getCreatedAt());
    }
}
