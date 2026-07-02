package com.mechanicfinder.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {
    private Long id;
    private Long userId;
    private String userFullName;
    private String userProfilePic;
    private Long mechanicId;
    private String mechanicShopName;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    private String comment;
    private List<String> imageUrls;

    // Reply
    private String reply;
    private String replyDate;

    // Report
    private Boolean reported;
    private String reportReason;
    private Long reportedById;

    private String createdAt;
}
