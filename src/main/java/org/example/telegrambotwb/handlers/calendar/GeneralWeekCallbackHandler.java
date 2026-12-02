package org.example.telegrambotwb.handlers.calendar;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.handlers.BaseCallbackHandler;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public abstract class GeneralWeekCallbackHandler extends BaseCallbackHandler {


    protected final TelegramCalendar telegramCalendar;

    protected GeneralWeekCallbackHandler(TelegramCalendar telegramCalendar) {
        this.telegramCalendar = telegramCalendar;
    }


    protected void editWeeksCalendar(TelegramLongPollingBot bot, Long chatId, Integer messageId, Integer yearNew, Integer monthNew, Integer nextShowWeekListState, String id ){

        EditMessageReplyMarkup editMessageReplyMarkup = new EditMessageReplyMarkup();
        editMessageReplyMarkup.setChatId(chatId);
        editMessageReplyMarkup.setMessageId(messageId);
        editMessageReplyMarkup.setReplyMarkup(telegramCalendar.createWeeksCalendar(yearNew, monthNew, nextShowWeekListState));

        try {
            bot.execute(editMessageReplyMarkup);
            answerCallback(bot, id);
        } catch (TelegramApiException e){
            System.out.println(e.getMessage());
        }

    }
}
