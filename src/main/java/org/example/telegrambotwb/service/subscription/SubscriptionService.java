package org.example.telegrambotwb.service.subscription;


import exception.SellerNotFoundException;
import javassist.NotFoundException;
import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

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

    public boolean hasSubscriptions(Long chatId){

        List<Subscription> subscriptions= subscriptionRepository.findByChatId(chatId);
        return false;

    }


    public Optional<InfoSellerResponseDto> checkPresenceSeller(String id){

        try {
            InfoSellerResponseDto infoSellerResponseDto = restClient.get()
                    .uri(baseUrl + "/api/Seller/" + id)
                    .header("X-Api-Key", xApiKey)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new RuntimeException("Error get data");
                    })
                    .body(InfoSellerResponseDto.class);

            return  Optional.ofNullable(infoSellerResponseDto);
        }
        catch (RestClientException exception) {
            throw new RuntimeException("Error calling API", exception);
        }

    }



}
