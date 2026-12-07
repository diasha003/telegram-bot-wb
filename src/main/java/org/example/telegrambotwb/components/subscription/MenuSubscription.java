package org.example.telegrambotwb.components.subscription;

import org.example.telegrambotwb.entity.subscription.ReportType;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;
import java.util.function.BiConsumer;

import static org.example.telegrambotwb.config.bot.BotCommands.ADD_SELLER;
import static org.example.telegrambotwb.config.bot.BotCommands.IGNORE_PREFIX;


@Component
public class MenuSubscription {

    public InlineKeyboardMarkup createMenuSubscription(Map<String, List<Subscription>> uuidListMap){

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        if(!uuidListMap.isEmpty()){

            uuidListMap.forEach((key, value) -> {

                List<InlineKeyboardButton> sellerMenuBar = new ArrayList<>();

                sellerMenuBar.add(InlineKeyboardButton.builder().text(key).callbackData(IGNORE_PREFIX).build());

                for(Subscription subscription : value){

                    sellerMenuBar.add(InlineKeyboardButton
                            .builder()
                            .text(subscription.getReportType() == ReportType.DAILY ? "✅ Ежедневные" :"✅ Еженедельные")
                            .callbackData(IGNORE_PREFIX).build());

                }

                buttons.add(sellerMenuBar);
            });

        }

        buttons.add(List.of(InlineKeyboardButton
                        .builder()
                        .text("Добавить селлера")
                        .callbackData(ADD_SELLER)
                        .build()
        ));

        markupInline.setKeyboard(buttons);

        return markupInline;

    }


    public void sendNoSubscriptionsMessage() {

    }

}
