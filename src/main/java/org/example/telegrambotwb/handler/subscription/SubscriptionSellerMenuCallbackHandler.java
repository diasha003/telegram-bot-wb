package org.example.telegrambotwb.handler.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.component.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.ChatSellerService;
import org.example.telegrambotwb.service.subscription.SellerReportSubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.SELLER_SUBSCRIPTION_REPORT_PREFIX;

@CallbackMethodAnnotation(SELLER_SUBSCRIPTION_REPORT_PREFIX)
public class SubscriptionSellerMenuCallbackHandler extends BaseSubscriptionMenuCallbackHandler{

    private final SellerReportSubscriptionService sellerReportSubscriptionService;

    protected SubscriptionSellerMenuCallbackHandler(MenuSubscription menuSubscription, SellerReportSubscriptionService sellerReportSubscriptionService) {
        super(menuSubscription);
        this.sellerReportSubscriptionService = sellerReportSubscriptionService;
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

        Optional<List<SellerReportSubscription>> updateSubscriptionList = sellerReportSubscriptionService.deleteBySellerAndGetSubscriptions(dto.getChatId(), dto.getSellerId());

        if(updateSubscriptionList.isEmpty()){
            editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), new HashMap<>(), callbackQuery.getId());
            return;
        }

        editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), updateSubscriptionList.get().stream().collect(Collectors.groupingBy(SellerReportSubscription::getSellerName)), callbackQuery.getId() );

    }
}
