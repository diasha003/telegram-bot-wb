package org.example.telegrambotwb.service.subscription;


import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.exception.SellerNotFoundException;
import org.example.telegrambotwb.repository.SellerReportSubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SellerReportSubscriptionService {

    @Value("${api.base.url}")
    private String baseUrl;

    @Value("${x.api.key}")
    private String xApiKey;

    private final SellerReportSubscriptionRepository sellerReportSubscriptionRepository;
    private final ChatSellerService chatSellerService;
    private final RestClient restClient;


    public SellerReportSubscriptionService(SellerReportSubscriptionRepository sellerReportSubscriptionRepository, ChatSellerService chatSellerService, RestClient restClient) {
        this.sellerReportSubscriptionRepository = sellerReportSubscriptionRepository;
        this.chatSellerService = chatSellerService;
        this.restClient = restClient;
    }

    public Map<String, List<SellerReportSubscription>> getSubscriptionsGroupedBySellerName(Long chatId){

        List<SellerReportSubscription> subscriptions= sellerReportSubscriptionRepository.findByChatId(chatId);
        return subscriptions.stream().collect(Collectors.groupingBy(SellerReportSubscription::getSellerName));

    }


    public Optional<InfoSellerResponseDto> getSellerById(String id){

        if(!isValidUuid(id)){
            return Optional.empty();
        }

        try {
            InfoSellerResponseDto infoSellerResponseDto = restClient.get()
                    .uri(baseUrl + "/api/Seller/{id}", id)
                    .header("X-Api-Key", xApiKey)
                    .retrieve()
                    .onStatus(
                            httpStatusCode -> httpStatusCode.value() == 404 || httpStatusCode.value() == 400,
                            ((request, response) -> {
                                throw new SellerNotFoundException("Seller not found for id: " + id);
                            })
                    )
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new RuntimeException("Client error: " + response.getStatusCode());
                    })
                    .body(InfoSellerResponseDto.class);

            return  Optional.ofNullable(infoSellerResponseDto);
        }
        catch (SellerNotFoundException exception){
            return Optional.empty();
        }
        catch (RestClientException exception) {
            throw new RuntimeException("Error calling API", exception);
        }

    }

    public boolean existsSubscription(Long chatId, UUID sellerId, ReportType reportType){

        return sellerReportSubscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType);

    }

    @Transactional
    public Optional<List<SellerReportSubscription>> addSubscriptionAndGetAll(Long chatId, UUID sellerId, String sellerName){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        List<SellerReportSubscription> subscriptionsToSave = new ArrayList<>();

        if(!sellerReportSubscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.DAILY)){
            subscriptionsToSave.add(new SellerReportSubscription(chatId, sellerId, sellerName, ReportType.DAILY));
        }

        if(!sellerReportSubscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.WEEKLY)){
            subscriptionsToSave.add(new SellerReportSubscription(chatId, sellerId, sellerName, ReportType.WEEKLY));
            checkChatSellerAndAdd(chatId, sellerId, sellerName);
        }

        if(subscriptionsToSave.isEmpty()){
            return Optional.empty();
        }

        sellerReportSubscriptionRepository.saveAll(subscriptionsToSave);

        return Optional.of(sellerReportSubscriptionRepository.findByChatId(chatId));

    }

    @Transactional
    public Optional<List<SellerReportSubscription>> addByReportTypeAndGetSubscriptions (Long chatId, UUID sellerId, ReportType reportType){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        if (sellerReportSubscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType)) {
            return Optional.empty();
        }

        Optional<InfoSellerResponseDto> sellerInfo = getSellerById(sellerId.toString());
        if (sellerInfo.isEmpty()) {
            return Optional.empty();
        }

        String sellerName = sellerInfo.get().getSellerName();

        if (!sellerReportSubscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType)) {

            sellerReportSubscriptionRepository.save(new SellerReportSubscription(chatId, sellerId, sellerName, reportType));
            checkChatSellerAndAdd(chatId, sellerId, sellerName);
        }


        return Optional.of(sellerReportSubscriptionRepository.findByChatId(chatId));

    }

    @Transactional
    public Optional<List<SellerReportSubscription>> deleteByReportTypeAndGetSubscriptions(Long chatId, UUID sellerId, ReportType reportType){

        sellerReportSubscriptionRepository.deleteByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType);

        List<SellerReportSubscription> actualSubscriptions = sellerReportSubscriptionRepository.findByChatId(chatId);

        checkChatSellerAndDelete(chatId, sellerId);

        if(actualSubscriptions.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualSubscriptions);
    }

    private void checkChatSellerAndDelete(Long chatId, UUID sellerId){

        boolean hasOtherSubscriptions = sellerReportSubscriptionRepository.existsByChatIdAndSellerId(chatId, sellerId);

        if(!hasOtherSubscriptions){
            chatSellerService.deleteByChatIdAndSellerId(chatId, sellerId);
        }

    }

    private void checkChatSellerAndAdd(Long chatId, UUID sellerId, String sellerName){

        boolean hasOtherSubscriptions = sellerReportSubscriptionRepository.existsByChatIdAndSellerId(chatId, sellerId);

        if(!hasOtherSubscriptions){
            chatSellerService.addChatSellerSubscriptionAndGetAll(chatId, sellerId, sellerName);
        }

    }



    @Transactional
    public Optional<List<SellerReportSubscription>> deleteBySellerAndGetSubscriptions(Long chatId, UUID sellerId){

        sellerReportSubscriptionRepository.deleteByChatIdAndSellerId(chatId, sellerId);

        List<SellerReportSubscription> actualSubscriptions = sellerReportSubscriptionRepository.findByChatId(chatId);

        checkChatSellerAndDelete(chatId, sellerId);

        if(actualSubscriptions.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualSubscriptions);
    }


    private boolean isValidUuid(String id){

        if(id == null){
            return false;
        }

        try {
            UUID.fromString(id.trim());
            return true;

        } catch (IllegalArgumentException exception){
            return false;
        }

    }



}
