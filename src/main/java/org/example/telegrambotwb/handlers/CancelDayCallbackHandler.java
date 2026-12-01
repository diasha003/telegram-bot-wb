package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.example.telegrambotwb.config.bot.BotCommands.CANCEL_PREFIX_DAYS;

@CallbackMethodAnnotation(CANCEL_PREFIX_DAYS)
public class CancelDayCallbackHandler extends GeneralDayCallbackHandler {

    protected CancelDayCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        super(jsonMapper, telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        LocalDate now = LocalDate.now();
        short year = (short) now.getYear();
        byte month = (byte) now.getMonth().getValue();

        CalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), CalendarCallbackDto.class);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, year, (byte) month, callbackData.getShowWeekList(), callbackQuery.getId());

    }
}
