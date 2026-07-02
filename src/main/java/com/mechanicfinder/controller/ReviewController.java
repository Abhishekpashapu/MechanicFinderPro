package com.mechanicfinder.controller;

import com.mechanicfinder.dto.ReviewDto;
import com.mechanicfinder.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mechanics/{mechanicId}/reviews")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reviews", description = "Review management endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    // ========================  LIST  ============================

    @GetMapping
    @Operation(summary = "Get mechanic reviews", description = "Returns paginated reviews for a mechanic")
    public ResponseEntity<Page<ReviewDto>> getReviews(
            @PathVariable Long mechanicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reviewService.getReviewsForMechanic(mechanicId, page, size));
    }

    // ========================  CREATE  ==========================

    @PostMapping
    @Operation(summary = "Create review", description = "Add a review for a mechanic")
    public ResponseEntity<ReviewDto> createReview(
            Principal principal,
            @PathVariable Long mechanicId,
            @Valid @RequestBody ReviewDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(principal.getName(), mechanicId, dto));
    }

    // ========================  IMAGE UPLOAD  =====================

    @PostMapping(value = "/{reviewId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload review images", description = "Upload images for a review (mechanic or admin only)")
    public ResponseEntity<List<String>> uploadImages(
            @PathVariable Long mechanicId,
            @PathVariable Long reviewId,
            @RequestParam("files") List<MultipartFile> files) {
        if (files == null || files.isEmpty() || files.stream().allMatch(MultipartFile::isEmpty)) {
            return ResponseEntity.badRequest().body(List.of());
        }
        return ResponseEntity.ok(reviewService.uploadReviewImages(reviewId, files));
    }

    // ========================  REPLY  ============================

    @PostMapping("/{reviewId}/reply")
    @Operation(summary = "Reply to review", description = "Mechanic or admin replies to a review")
    public ResponseEntity<ReviewDto> replyToReview(
            Principal principal,
            @PathVariable Long mechanicId,
            @PathVariable Long reviewId,
            @RequestBody Map<String, String> body) {
        String replyText = body.get("reply");
        if (replyText == null || replyText.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(
                reviewService.replyToReview(reviewId, replyText, principal.getName()));
    }

    // ========================  REPORT  ===========================

    @PostMapping("/{reviewId}/report")
    @Operation(summary = "Report review", description = "Report a review as inappropriate")
    public ResponseEntity<ReviewDto> reportReview(
            Principal principal,
            @PathVariable Long mechanicId,
            @PathVariable Long reviewId,
            @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        if (reason == null || reason.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(
                reviewService.reportReview(reviewId, reason, principal.getName()));
    }
}
