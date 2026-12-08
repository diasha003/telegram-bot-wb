package org.example.telegrambotwb.repository;


import org.example.telegrambotwb.entity.subscription.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByChatId(Long chatId);

    Boolean existsByChatIdAndSellerIdAndReportType(Long chatId, UUID sellerId, ReportType reportType);

    void deleteByChatIdAndSellerIdAndReportType(Long chatId, UUID sellerId, ReportType reportType);

    void deleteByChatIdAndSellerId (Long chatId, UUID sellerId);


}
