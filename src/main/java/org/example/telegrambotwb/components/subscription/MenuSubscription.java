package org.example.telegrambotwb.components.subscription;

import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.subscription.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.*;

import static org.example.telegrambotwb.config.bot.BotCommands.*;


@Component
public class MenuSubscription {

    public InlineKeyboardMarkup createMenuSubscription(Map<String, List<Subscription>> subscriptions){

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        if(!subscriptions.isEmpty()){

            subscriptions.forEach((key, value) -> {

                List<InlineKeyboardButton> sellerMenuBar = new ArrayList<>();

                sellerMenuBar.add(InlineKeyboardButton.builder().text(key).callbackData(IGNORE_PREFIX).build());

                for(Subscription subscription : value){

                    SubscriptionCallbackDto subscriptionCallbackDto = new SubscriptionCallbackDto(subscription.getChatId(), subscription.getSellerId());
                    String callbackType = (subscription.getReportType() == ReportType.DAILY) ? DAILY_SUBSCRIPTION_REPORT_PREFIX : WEEKLY_SUBSCRIPTION_REPORT_PREFIX;
                    String resultCallback = callbackType + ":" + subscriptionCallbackDto.toBase64();

                    sellerMenuBar.add(InlineKeyboardButton
                            .builder()
                            .text(subscription.getReportType() == ReportType.DAILY ? "✅ Ежедневные" :"✅ Еженедельные")
                            .callbackData(resultCallback).build());

                }

                buttons.add(sellerMenuBar);
            });

        }

        buttons.add(List.of(InlineKeyboardButton
                        .builder()
                        .text("Добавить селлера")
                        .callbackData(ADD_SELLER_PREFIX)
                        .build()
        ));

        markupInline.setKeyboard(buttons);

        return markupInline;

    }

}
