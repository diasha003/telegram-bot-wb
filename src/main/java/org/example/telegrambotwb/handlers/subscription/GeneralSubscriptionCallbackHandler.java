package org.example.telegrambotwb.handlers.subscription;

import org.example.telegrambotwb.components.subscription.MenuSubscription;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.handlers.BaseCallbackHandler;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;

public abstract class GeneralSubscriptionCallbackHandler extends BaseCallbackHandler {

    private final MenuSubscription menuSubscription;

    protected GeneralSubscriptionCallbackHandler(MenuSubscription menuSubscription) {
        this.menuSubscription = menuSubscription;
    }


    protected void updateMenuSubscription (TelegramLongPollingBot bot, Long chatId, Map<String, List<Subscription>> updateListSubscription, String textMessage ){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(textMessage);
        sendMessage.setReplyMarkup(menuSubscription.createMenuSubscription(updateListSubscription));

        try {
            bot.execute(sendMessage);
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }

    }

}
