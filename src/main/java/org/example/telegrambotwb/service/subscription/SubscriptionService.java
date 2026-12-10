package org.example.telegrambotwb.service.subscription;


import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.exception.SellerNotFoundException;
import org.example.telegrambotwb.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SubscriptionService {

    @Value("${api.base.url}")
    private String baseUrl;

    @Value("${x.api.key}")
    private String xApiKey;

    private final SubscriptionRepository subscriptionRepository;
    private final RestClient restClient;


    public SubscriptionService(SubscriptionRepository subscriptionRepository, RestClient restClient) {
        this.subscriptionRepository = subscriptionRepository;
        this.restClient = restClient;
    }

    public Map<String, List<Subscription>> getSubscriptionsGroupedBySellerName(Long chatId){

        List<Subscription> subscriptions= subscriptionRepository.findByChatId(chatId);
        return subscriptions.stream().collect(Collectors.groupingBy(Subscription::getSellerName));

    }

    public Map<UUID, List<Subscription>> getAllSubscriptionsGroupedBySellerId(){

        List<Subscription> subscriptions= subscriptionRepository.findAll();
        return subscriptions.stream().collect(Collectors.groupingBy(Subscription::getSellerId));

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

        return subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType);

    }

    @Transactional
    public Optional<List<Subscription>> addSubscriptionAndGetAll(Long chatId, UUID sellerId, String sellerName){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        List<Subscription> subscriptionsToSave = new ArrayList<>();

        if(!subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.DAILY)){
            subscriptionsToSave.add(new Subscription(chatId, sellerId, sellerName, ReportType.DAILY));
        }

        if(!subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.WEEKLY)){
            subscriptionsToSave.add(new Subscription(chatId, sellerId, sellerName, ReportType.WEEKLY));
        }

        if(subscriptionsToSave.isEmpty()){
            return Optional.empty();
        }

        subscriptionRepository.saveAll(subscriptionsToSave);

        return Optional.of(subscriptionRepository.findByChatId(chatId));

    }

    public Optional<List<Subscription>> addByReportTypeAndGetSubscriptions (Long chatId, UUID sellerId, ReportType reportType){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        if (subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType)) {
            return Optional.empty();
        }

        Optional<InfoSellerResponseDto> sellerInfo = getSellerById(sellerId.toString());
        if (sellerInfo.isEmpty()) {
            return Optional.empty();
        }

        String sellerName = sellerInfo.get().getSellerName();
        return Optional.of(saveReportSubscriptionAndGetAll(chatId, sellerId, sellerName, reportType));

    }

    @Transactional
    protected List<Subscription> saveReportSubscriptionAndGetAll(Long chatId, UUID sellerId, String sellerName, ReportType reportType
    ) {
        if (!subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType)) {
            subscriptionRepository.save(new Subscription(chatId, sellerId, sellerName, reportType));
        }
        return subscriptionRepository.findByChatId(chatId);
    }


    @Transactional
    public Optional<List<Subscription>> deleteByReportTypeAndGetSubscriptions(Long chatId, UUID sellerId, ReportType reportType){

        subscriptionRepository.deleteByChatIdAndSellerIdAndReportType(chatId, sellerId, reportType);

        List<Subscription> actualSubscriptions = subscriptionRepository.findByChatId(chatId);

        if(actualSubscriptions.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualSubscriptions);
    }

    @Transactional
    public Optional<List<Subscription>> deleteBySellerAndGetSubscriptions(Long chatId, UUID sellerId){

        subscriptionRepository.deleteByChatIdAndSellerId(chatId, sellerId);

        List<Subscription> actualSubscriptions = subscriptionRepository.findByChatId(chatId);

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
