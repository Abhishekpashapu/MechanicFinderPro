package com.mechanicfinder.controller;

import com.mechanicfinder.dto.PaymentDto;
import com.mechanicfinder.dto.PaymentRequest;
import com.mechanicfinder.service.InvoiceService;
import com.mechanicfinder.service.PaymentService;
import com.mechanicfinder.repository.PaymentRepository;
import com.mechanicfinder.entity.Payment;
import com.mechanicfinder.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing and history endpoints")
public class PaymentController {

    private final PaymentService paymentService;
    private final InvoiceService invoiceService;
    private final PaymentRepository paymentRepository;

    // =========================================================================
    // PROCESS PAYMENT
    // =========================================================================

    @PostMapping
    @Operation(summary = "Process a payment", description = "Process payment for a booking (UPI/CARD/CASH)")
    public ResponseEntity<PaymentDto> processPayment(
            Principal principal,
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.processPayment(principal.getName(), request));
    }

    // =========================================================================
    // PAYMENT HISTORY
    // =========================================================================

    @GetMapping
    @Operation(summary = "Get user payment history")
    public ResponseEntity<Page<PaymentDto>> getPaymentHistory(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getUserPayments(principal.getName(), page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment details")
    public ResponseEntity<PaymentDto> getPayment(
            Principal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(principal.getName(), id));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get payment by booking")
    public ResponseEntity<PaymentDto> getPaymentByBooking(
            Principal principal,
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(paymentService.getPaymentByBooking(principal.getName(), bookingId));
    }

    // =========================================================================
    // INVOICE / RECEIPT
    // =========================================================================

    @GetMapping("/{id}/invoice")
    @Operation(summary = "View invoice HTML")
    public ResponseEntity<String> viewInvoice(Principal principal, @PathVariable Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (!payment.getUser().getEmail().equals(principal.getName())) {
            return ResponseEntity.status(403).body("Access denied");
        }

        String html = invoiceService.generateInvoiceHtml(payment);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }
}
