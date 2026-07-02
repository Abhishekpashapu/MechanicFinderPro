package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews", indexes = {
        @Index(name = "idx_review_mechanic", columnList = "mechanic_id"),
        @Index(name = "idx_review_user", columnList = "user_id"),
        @Index(name = "idx_review_reported", columnList = "reported")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"user", "mechanic", "reportedBy"})
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mechanic_id", nullable = false)
    private Mechanic mechanic;

    @Column(nullable = false)
    @Builder.Default
    private Integer rating = 5;

    @Column(length = 2000)
    private String comment;

    // ========== Review Images ==========
    @Column(length = 2000)
    private String imageUrls; // comma-separated URLs

    // ========== Reply (mechanic/admin response) ==========
    @Column(length = 2000)
    private String reply;

    private LocalDateTime replyDate;

    // ========== Reporting ==========
    @Column(nullable = false)
    @Builder.Default
    private Boolean reported = false;

    @Column(length = 500)
    private String reportReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by_id")
    private User reportedBy;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
