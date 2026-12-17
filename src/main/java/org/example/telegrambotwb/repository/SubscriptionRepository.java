package org.example.telegrambotwb.repository;


import org.example.telegrambotwb.dto.SubscriptionNotificationDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByChatId(Long chatId);

    Boolean existsByChatIdAndSellerIdAndReportType(Long chatId, UUID sellerId, ReportType reportType);

    void deleteByChatIdAndSellerIdAndReportType(Long chatId, UUID sellerId, ReportType reportType);

    void deleteByChatIdAndSellerId (Long chatId, UUID sellerId);

    @Query("""
        SELECT new org.example.telegrambotwb.dto.SubscriptionNotificationDto(
            sub.chatId, sub.reportType, sub.sellerId, notif.reportId
        )
        FROM Subscription sub
        LEFT JOIN Notification notif ON sub.sellerId = notif.sellerId and sub.reportType = notif.reportType""")
    List<SubscriptionNotificationDto> findAllSubscriptionsWithLastNotification();


}
