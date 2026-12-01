package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import tools.jackson.databind.json.JsonMapper;

public abstract class GeneralWeekCallbackHandler extends BaseCallbackHandler {


    protected GeneralWeekCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        super(jsonMapper, telegramCalendar);
    }

    protected void editWeeksCalendar(TelegramLongPollingBot bot, Long chatId, Integer messageId, int yearNew, int monthNew, byte nextShowWeekListState, String id ){

        EditMessageReplyMarkup editMessageReplyMarkup = new EditMessageReplyMarkup();
        editMessageReplyMarkup.setChatId(chatId);
        editMessageReplyMarkup.setMessageId(messageId);
        editMessageReplyMarkup.setReplyMarkup(telegramCalendar.createWeeksCalendar((short) yearNew, (byte) monthNew, nextShowWeekListState));

        try {
            bot.execute(editMessageReplyMarkup);
            answerCallback(bot, id);
        } catch (TelegramApiException e){
            System.out.println(e.getMessage());
        }

    }
}
