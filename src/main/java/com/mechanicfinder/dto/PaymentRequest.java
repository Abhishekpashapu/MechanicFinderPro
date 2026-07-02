package com.mechanicfinder.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Payment method is required")
    private String paymentMethod; // UPI, CARD, CASH

    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    // UPI fields
    @Size(max = 100)
    private String upiId;

    // Card fields
    @Size(min = 4, max = 4, message = "Last 4 digits required")
    private String cardLastFour;

    @Size(max = 100)
    private String cardHolderName;

    @Size(max = 20)
    private String cardType;

    @Size(max = 200)
    private String notes;
}
