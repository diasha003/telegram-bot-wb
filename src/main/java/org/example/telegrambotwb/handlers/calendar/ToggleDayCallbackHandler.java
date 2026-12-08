package org.example.telegrambotwb.handlers.calendar;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.calendar.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static org.example.telegrambotwb.config.bot.BotCommands.TOGGLE_DAYS_PREFIX;

@CallbackMethodAnnotation(TOGGLE_DAYS_PREFIX)
public class ToggleDayCallbackHandler extends BaseDayCallbackHandler {


    protected ToggleDayCallbackHandler(TelegramCalendar telegramCalendar) {
        super(telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split(":");
        String payload = parts[parts.length - 1];
        CalendarCallbackDto callbackData = CalendarCallbackDto.fromBase64(payload);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, callbackData.getYear(), callbackData.getMonth(),  (callbackData.getShowWeekList() == 1 ? 0: 1), callbackQuery.getId());

    }
}
