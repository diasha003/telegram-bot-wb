package org.example.telegrambotwb.handlers.calendar;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.calendar.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.time.LocalDate;

import static org.example.telegrambotwb.config.bot.BotCommands.CANCEL_PREFIX_WEEKS;

@CallbackMethodAnnotation(CANCEL_PREFIX_WEEKS)
public class CancelWeekCallbackHandler extends BaseWeekCallbackHandler {


    protected CancelWeekCallbackHandler(TelegramCalendar telegramCalendar) {
        super(telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split(":");
        String payload = parts[parts.length - 1];

        LocalDate now = LocalDate.now();
        Integer year = now.getYear();
        Integer month = now.getMonth().getValue();

        CalendarCallbackDto callbackData = CalendarCallbackDto.fromBase64(payload);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editWeeksCalendar(bot, chatId, messageId, year, month, callbackData.getShowWeekList(), callbackQuery.getId());

    }
}
