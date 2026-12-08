package org.example.telegrambotwb.handlers.calendar;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.calendar.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.time.YearMonth;

import static org.example.telegrambotwb.config.bot.BotCommands.PREV_PREFIX_DAYS;

@CallbackMethodAnnotation(PREV_PREFIX_DAYS)
public class PrevDayCallbackHandler  extends BaseDayCallbackHandler {


    protected PrevDayCallbackHandler(TelegramCalendar telegramCalendar) {
        super(telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split(":");
        String payload = parts[parts.length - 1];
        CalendarCallbackDto callbackData = CalendarCallbackDto.fromBase64(payload);

        YearMonth targetDate = YearMonth.of(callbackData.getYear(), callbackData.getMonth()).minusMonths(1);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, targetDate.getYear(), targetDate.getMonth().getValue(), callbackData.getShowWeekList(), callbackQuery.getId());


    }
}
