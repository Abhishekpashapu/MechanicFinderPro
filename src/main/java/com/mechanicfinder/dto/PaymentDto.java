package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long id;
    private Long bookingId;
    private Long userId;
    private String userFullName;
    private Long mechanicId;
    private String mechanicShopName;
    private BigDecimal amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private String upiId;
    private String upiTransactionRef;
    private String cardLastFour;
    private String cardHolderName;
    private String cardType;
    private String receiptNumber;
    private String invoiceUrl;
    private String notes;
    private String paidAt;
    private String createdAt;
}
