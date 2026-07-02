package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_estimates", indexes = {
        @Index(name = "idx_repair_vehicle_type", columnList = "vehicleType"),
        @Index(name = "idx_repair_category", columnList = "problemCategory"),
        @Index(name = "idx_repair_keywords", columnList = "keywords")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class RepairEstimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 10)
    private String vehicleType; // BIKE, CAR

    @Column(nullable = false, length = 100)
    private String problemCategory;

    @Column(nullable = false, length = 500)
    private String problemDescription;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String suggestedFix;

    /** Comma-separated keywords for fuzzy matching */
    @Column(length = 500)
    private String keywords;

    @Column(precision = 10, scale = 2)
    private BigDecimal estimatedCostMin;

    @Column(precision = 10, scale = 2)
    private BigDecimal estimatedCostMax;

    /** Estimated time in minutes */
    @Column(nullable = false)
    private Integer estimatedTimeMin;

    /** Estimated time in minutes */
    @Column(nullable = false)
    private Integer estimatedTimeMax;

    @Column(length = 20)
    private String difficultyLevel; // EASY, MEDIUM, HARD

    /** Popularity score 0.0–1.0 */
    @Column(nullable = false)
    @Builder.Default
    private Double commonRating = 0.5;

    /** Parts typically needed for this repair */
    @Column(columnDefinition = "TEXT")
    private String requiredParts;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
