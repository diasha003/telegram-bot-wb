package org.example.telegrambotwb.repository;

import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.ChatSeller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatSellerRepository extends JpaRepository<ChatSeller, Long> {

    List<ChatSeller> findByChatId(Long chatId);

    Boolean existsByChatIdAndSellerId(Long chatId, UUID sellerId);

    void deleteByChatIdAndSellerId (Long chatId, UUID sellerId);



}
