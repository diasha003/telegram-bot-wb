package org.example.telegrambotwb.handler.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.component.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.SELLER_SUBSCRIPTION_REPORT_PREFIX;

@CallbackMethodAnnotation(SELLER_SUBSCRIPTION_REPORT_PREFIX)
public class SubscriptionSellerMenuCallbackHandler extends BaseSubscriptionMenuCallbackHandler{

    private final SubscriptionService subscriptionService;

    protected SubscriptionSellerMenuCallbackHandler(MenuSubscription menuSubscription, SubscriptionService subscriptionService) {
        super(menuSubscription);
        this.subscriptionService = subscriptionService;
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        if (!(bot instanceof TelegramBotWB myBot)) {
            return;
        }

        Long chatId = callbackQuery.getMessage().getChatId();
        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split(":");
        String payload = parts[parts.length - 1];


        SubscriptionCallbackDto dto = SubscriptionCallbackDto.fromBase64(payload);

        Optional<List<Subscription>> updateSubscriptionList = subscriptionService.deleteBySellerAndGetSubscriptions(dto.getChatId(), dto.getSellerId());

        if(updateSubscriptionList.isEmpty()){
            //myBot.customSendMessage(chatId, "Активных подписок нет");
            editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), new HashMap<>(), callbackQuery.getId());
            return;
        }

        editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), updateSubscriptionList.get().stream().collect(Collectors.groupingBy(Subscription::getSellerName)), callbackQuery.getId() );

    }
}
