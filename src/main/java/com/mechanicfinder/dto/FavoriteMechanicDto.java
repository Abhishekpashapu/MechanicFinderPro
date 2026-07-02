package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteMechanicDto {
    private Long id;
    private Long userId;
    private Long mechanicId;
    private String mechanicShopName;
    private String mechanicSpecialty;
    private String mechanicCity;
    private Double mechanicRating;
    private Integer mechanicTotalReviews;
    private String mechanicPhone;
    private String mechanicImageUrl;
    private Boolean mechanicVerified;
    private String createdAt;
}
