package com.mechanicfinder.service;

import com.mechanicfinder.dto.ReviewDto;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.Review;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.MechanicRepository;
import com.mechanicfinder.repository.ReviewRepository;
import com.mechanicfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;

    @Value("${app.upload.dir:uploads/reviews}")
    private String uploadDir;

    // =========================================================================
    // READ
    // =========================================================================

    public Page<ReviewDto> getReviewsForMechanic(Long mechanicId, int page, int size) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));
        Pageable pageable = PageRequest.of(page, size);
        return reviewRepository.findByMechanicOrderByCreatedAtDesc(mechanic, pageable)
                .map(this::toDto);
    }

    // =========================================================================
    // CREATE
    // =========================================================================

    @Transactional
    public ReviewDto createReview(String userEmail, Long mechanicId, ReviewDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        if (reviewRepository.existsByUserAndMechanic(user, mechanic)) {
            throw new BadRequestException("You have already reviewed this mechanic");
        }

        if (dto.getRating() < 1 || dto.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        // Convert image URLs list to comma-separated string
        String imageUrlsStr = null;
        if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
            imageUrlsStr = String.join(",", dto.getImageUrls());
        }

        Review review = Review.builder()
                .user(user)
                .mechanic(mechanic)
                .rating(dto.getRating())
                .comment(dto.getComment())
                .imageUrls(imageUrlsStr)
                .build();

        Review saved = reviewRepository.save(review);

        // Update mechanic average rating
        updateMechanicRating(mechanic);

        log.info("Review created by user: {} for mechanic: {} with rating: {}",
                user.getEmail(), mechanic.getShopName(), dto.getRating());
        return toDto(saved);
    }

    // =========================================================================
    // IMAGE UPLOAD
    // =========================================================================

    public List<String> uploadReviewImages(Long reviewId, List<MultipartFile> files) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        List<String> uploadedUrls = new ArrayList<>();

        try {
            Path uploadPath = Paths.get(uploadDir, String.valueOf(reviewId));
            Files.createDirectories(uploadPath);

            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;

                String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                String url = "/api/uploads/reviews/" + reviewId + "/" + filename;
                uploadedUrls.add(url);
            }

            // Merge with existing URLs
            List<String> existingUrls = getImageUrlList(review.getImageUrls());
            existingUrls.addAll(uploadedUrls);
            review.setImageUrls(String.join(",", existingUrls));
            reviewRepository.save(review);

        } catch (IOException e) {
            log.error("Failed to upload review images", e);
            throw new RuntimeException("Failed to upload images", e);
        }

        return uploadedUrls;
    }

    // =========================================================================
    // REPLY
    // =========================================================================

    @Transactional
    public ReviewDto replyToReview(Long reviewId, String replyText, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        // Only the mechanic or admin can reply
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.name().equals("ROLE_ADMIN"));
        boolean isMechanicOwner = review.getMechanic().getEmail().equals(userEmail);

        if (!isAdmin && !isMechanicOwner) {
            throw new BadRequestException("Only the mechanic or admin can reply to reviews");
        }

        review.setReply(replyText);
        review.setReplyDate(LocalDateTime.now());
        Review saved = reviewRepository.save(review);

        log.info("Reply added to review {} by {}", reviewId, userEmail);
        return toDto(saved);
    }

    // =========================================================================
    // REPORT
    // =========================================================================

    @Transactional
    public ReviewDto reportReview(Long reviewId, String reason, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        User reporter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (review.getReported()) {
            throw new BadRequestException("This review has already been reported");
        }

        review.setReported(true);
        review.setReportReason(reason);
        review.setReportedBy(reporter);
        Review saved = reviewRepository.save(review);

        log.info("Review {} reported by {}: {}", reviewId, userEmail, reason);
        return toDto(saved);
    }

    // =========================================================================
    // UTILITY
    // =========================================================================

    @Transactional
    public void updateMechanicRating(Mechanic mechanic) {
        List<Review> reviews = reviewRepository.findByMechanicOrderByCreatedAtDesc(mechanic, Pageable.unpaged())
                .getContent();

        double avgRating = reviews.stream()
                .filter(r -> !r.getReported()) // Don't count reported reviews in rating
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        long totalReviews = reviewRepository.countByMechanic(mechanic);

        mechanic.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
        mechanic.setTotalReviews((int) totalReviews);
        mechanicRepository.save(mechanic);
    }

    private List<String> getImageUrlList(String imageUrls) {
        if (imageUrls == null || imageUrls.isBlank()) return new ArrayList<>();
        return Arrays.stream(imageUrls.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private ReviewDto toDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .userId(review.getUser().getId())
                .userFullName(review.getUser().getFullName())
                .mechanicId(review.getMechanic().getId())
                .mechanicShopName(review.getMechanic().getShopName())
                .rating(review.getRating())
                .comment(review.getComment())
                .imageUrls(getImageUrlList(review.getImageUrls()))
                .reply(review.getReply())
                .replyDate(review.getReplyDate() != null ? review.getReplyDate().toString() : null)
                .reported(review.getReported())
                .reportReason(review.getReportReason())
                .reportedById(review.getReportedBy() != null ? review.getReportedBy().getId() : null)
                .createdAt(review.getCreatedAt() != null ? review.getCreatedAt().toString() : null)
                .build();
    }
}
