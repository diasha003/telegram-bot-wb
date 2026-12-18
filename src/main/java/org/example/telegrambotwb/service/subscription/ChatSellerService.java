package org.example.telegrambotwb.service.subscription;

import org.example.telegrambotwb.dto.ChatSellerDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.ChatSeller;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.repository.ChatSellerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ChatSellerService {

    private final ChatSellerRepository chatSellerRepository;

    public ChatSellerService(ChatSellerRepository chatSellerRepository) {
        this.chatSellerRepository = chatSellerRepository;
    }

    public List<ChatSeller> getAllSellerSubscriptionByChatId(Long chatId){

        return chatSellerRepository.findByChatId(chatId);

    }

    @Transactional
    public Optional<List<ChatSeller>> addChatSellerSubscriptionAndGetAll(Long chatId, UUID sellerId, String sellerName){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        List<ChatSeller> subscriptionsToSave = new ArrayList<>();

        if(!chatSellerRepository.existsByChatIdAndSellerId(chatId, sellerId)){
            subscriptionsToSave.add(new ChatSeller(chatId, sellerId, sellerName));
        }


        if(subscriptionsToSave.isEmpty()){
            return Optional.empty();
        }

        chatSellerRepository.saveAll(subscriptionsToSave);

        return Optional.of(chatSellerRepository.findByChatId(chatId));

    }

    @Transactional
    public Optional<List<ChatSeller>> deleteByChatIdAndSellerIdAndGetSubscriptions(Long chatId, UUID sellerId){

        chatSellerRepository.deleteByChatIdAndSellerId(chatId, sellerId);

        List<ChatSeller> actualSubscriptions = chatSellerRepository.findByChatId(chatId);

        if(actualSubscriptions.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualSubscriptions);
    }

    @Transactional
    public void deleteByChatIdAndSellerId(Long chatId, UUID sellerId){

        chatSellerRepository.deleteByChatIdAndSellerId(chatId, sellerId);

    }

}
