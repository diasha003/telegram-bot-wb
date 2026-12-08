package org.example.telegrambotwb.handlers.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.components.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.callback.calendar.CalendarWeekPeriodCallbackDto;
import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.subscription.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.DAILY_REPORT_PREFIX;

@CallbackMethodAnnotation(DAILY_REPORT_PREFIX)
public class SubscriptionMenuCallbackHandler extends BaseSubscriptionMenuCallbackHandler {

    private final SubscriptionService subscriptionService;


    protected SubscriptionMenuCallbackHandler(MenuSubscription menuSubscription, SubscriptionService subscriptionService) {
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

        Optional<List<Subscription>> updateSubscriptionList = subscriptionService.deleteSelectedSubscription(dto.getChatId(), dto.getSellerId(), "DAILY");

        if(updateSubscriptionList.isEmpty()){
            myBot.customSendMessage(chatId, "Активных подписок нет");
            return;
        }

        editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), updateSubscriptionList.get().stream().collect(Collectors.groupingBy(Subscription::getSellerName)), callbackQuery.getId() );

    }
}
