package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.YearMonth;

import static org.example.telegrambotwb.config.bot.BotCommands.PREV_PREFIX_WEEKS;

@CallbackMethodAnnotation(PREV_PREFIX_WEEKS)
public class PrevWeekCallbackHandler extends GeneralWeekCallbackHandler {


    protected PrevWeekCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        super(jsonMapper, telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        CalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), CalendarCallbackDto.class);
        YearMonth targetDate = YearMonth.of(callbackData.getYear(), callbackData.getMonth()).minusMonths(1);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editWeeksCalendar(bot, chatId, messageId, targetDate.getYear(), (byte) targetDate.getMonth().getValue(), callbackData.getShowWeekList(), callbackQuery.getId());

    }
}
