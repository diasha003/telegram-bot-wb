package org.example.telegrambotwb.handler.subscription;

import org.example.telegrambotwb.component.subscription.MenuSubscription;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.handler.BaseCallbackHandler;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;

public abstract class BaseSubscriptionMenuCallbackHandler extends BaseCallbackHandler {

    private final MenuSubscription menuSubscription;

    protected BaseSubscriptionMenuCallbackHandler(MenuSubscription menuSubscription) {
        this.menuSubscription = menuSubscription;
    }


    protected void updateMenuSubscription (TelegramLongPollingBot bot, Long chatId, Map<String, List<SellerReportSubscription>> updateListSubscription, String textMessage ){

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

    protected void editMenuSubscription (TelegramLongPollingBot bot, Long chatId, Integer messageId, Map<String, List<SellerReportSubscription>> updateListSubscription, String id ){

        EditMessageReplyMarkup editMessageReplyMarkup = new EditMessageReplyMarkup();
        editMessageReplyMarkup.setChatId(chatId);
        editMessageReplyMarkup.setMessageId(messageId);
        editMessageReplyMarkup.setReplyMarkup(menuSubscription.createMenuSubscription(updateListSubscription));

        try {
            bot.execute(editMessageReplyMarkup);
            answerCallback(bot, id);
        } catch (TelegramApiException e){
            System.out.println(e.getMessage());
        }

    }

}
