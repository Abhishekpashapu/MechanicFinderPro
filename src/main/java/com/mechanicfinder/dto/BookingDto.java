package com.mechanicfinder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    private Long id;
    private Long userId;
    private String userFullName;
    private String userEmail;
    private String userPhone;
    private Long mechanicId;
    private String mechanicShopName;
    private String mechanicSpecialty;
    private String mechanicCity;
    private LocalDateTime bookingDate;
    private String description;
    private String vehicleModel;
    private String vehicleNumber;
    private String vehicleType;
    private String status;
    private BigDecimal cost;
    private boolean paid;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
