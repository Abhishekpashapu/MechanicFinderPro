package com.mechanicfinder.repository;

import com.mechanicfinder.entity.Notification;
import com.mechanicfinder.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);

    long countByUserAndIsReadFalse(User user);

    long countByUser(User user);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now, n.status = 'READ' WHERE n.user = :user AND n.isRead = false")
    int markAllAsRead(@Param("user") User user, @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now, n.status = 'READ' WHERE n.id = :id AND n.user = :user")
    int markAsRead(@Param("id") Long id, @Param("user") User user, @Param("now") LocalDateTime now);

    // For reminders: find pending notifications of a type within a time window
    long countByTypeAndStatusAndCreatedAtAfter(
            Notification.NotificationType type,
            Notification.NotificationStatus status,
            LocalDateTime after);

    // Find notifications for a specific entity
    List<Notification> findByRelatedEntityTypeAndRelatedEntityId(
            String relatedEntityType, Long relatedEntityId);
}
