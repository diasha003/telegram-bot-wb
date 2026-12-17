package org.example.telegrambotwb.repository;

import org.example.telegrambotwb.dto.SubscriptionNotificationDto;
import org.example.telegrambotwb.entity.notification.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Modifying
    @Query(value = """
                    INSERT INTO notifications (seller_id, report_id, type)
                    VALUES (:sellerId, :reportId, :type)
                    ON CONFLICT (seller_id, type)
                    DO UPDATE SET report_id = EXCLUDED.report_id
                    WHERE notifications.report_id <> EXCLUDED.report_id
                    """, nativeQuery = true)
   int upsert(UUID sellerId, UUID reportId, String type);

    @Query("""
        SELECT new org.example.telegrambotwb.dto.SubscriptionNotificationDto(
            sub.chatId, sub.reportType, sub.sellerId, notif.reportId
        )
        FROM Subscription sub
        LEFT JOIN Notification notif ON sub.sellerId = notif.sellerId""")
    List<SubscriptionNotificationDto> findAllWithSubscription();

}
