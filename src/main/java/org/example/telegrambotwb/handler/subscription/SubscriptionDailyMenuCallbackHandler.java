package org.example.telegrambotwb.handler.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.component.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SellerReportSubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.DAILY_SUBSCRIPTION_REPORT_PREFIX;

@CallbackMethodAnnotation(DAILY_SUBSCRIPTION_REPORT_PREFIX)
public class SubscriptionDailyMenuCallbackHandler extends BaseSubscriptionMenuCallbackHandler {

    private final SellerReportSubscriptionService sellerReportSubscriptionService;


    protected SubscriptionDailyMenuCallbackHandler(MenuSubscription menuSubscription, SellerReportSubscriptionService sellerReportSubscriptionService) {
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

        Optional<List<SellerReportSubscription>> updateSubscriptionList = Optional.empty();

        if(sellerReportSubscriptionService.existsSubscription(dto.getChatId(), dto.getSellerId(), ReportType.DAILY)){

           updateSubscriptionList = sellerReportSubscriptionService.deleteByReportTypeAndGetSubscriptions(dto.getChatId(), dto.getSellerId(), ReportType.DAILY);

        } else {

            updateSubscriptionList = sellerReportSubscriptionService.addByReportTypeAndGetSubscriptions(dto.getChatId(), dto.getSellerId(), ReportType.DAILY);

        }

        if(updateSubscriptionList.isEmpty()){
            myBot.customSendMessage(chatId, "Активных подписок нет");
            return;
        }

        editMenuSubscription(bot, chatId, callbackQuery.getMessage().getMessageId(), updateSubscriptionList.get().stream().collect(Collectors.groupingBy(SellerReportSubscription::getSellerName)), callbackQuery.getId() );

    }
}
