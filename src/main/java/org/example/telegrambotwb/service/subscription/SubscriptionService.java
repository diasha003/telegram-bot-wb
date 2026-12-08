package org.example.telegrambotwb.service.subscription;


import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.subscription.ReportType;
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

    public Map<String, List<Subscription>> hasSubscriptions(Long chatId){

        List<Subscription> subscriptions= subscriptionRepository.findByChatId(chatId);
        return subscriptions.stream().collect(Collectors.groupingBy(Subscription::getSellerName));

    }


    public Optional<InfoSellerResponseDto> checkPresenceSeller(String id){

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

    @Transactional
    public Optional<List<Subscription>> addSubscription(Long chatId, UUID sellerId, String sellerName){

        Objects.requireNonNull(chatId);
        Objects.requireNonNull(sellerId);

        List<Subscription> subscriptions = new ArrayList<>();

        if(!subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.DAILY)){
            subscriptions.add(new Subscription(chatId, sellerId, sellerName, ReportType.DAILY));
        }

        if(!subscriptionRepository.existsByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.WEEKLY)){
            subscriptions.add(new Subscription(chatId, sellerId, sellerName, ReportType.WEEKLY));
        }

        if(subscriptions.isEmpty()){
            return Optional.empty();
        }

        subscriptionRepository.saveAll(subscriptions);

        return Optional.of(subscriptionRepository.findAll());

    }

    @Transactional
    public Optional<List<Subscription>> deleteSelectedSubscriptionByReportType(Long chatId, UUID sellerId, String reportType){

        subscriptionRepository.deleteByChatIdAndSellerIdAndReportType(chatId, sellerId, ReportType.valueOf(reportType));

        List<Subscription> actualeSubscriptionList = subscriptionRepository.findAll();

        if(actualeSubscriptionList.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualeSubscriptionList);
    }

    @Transactional
    public Optional<List<Subscription>> deleteSelectedSubscriptionBySeller(Long chatId, UUID sellerId){

        subscriptionRepository.deleteByChatIdAndSellerId(chatId, sellerId);

        List<Subscription> actualeSubscriptionList = subscriptionRepository.findAll();

        if(actualeSubscriptionList.isEmpty()){
            return Optional.empty();
        }

        return Optional.of(actualeSubscriptionList);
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
