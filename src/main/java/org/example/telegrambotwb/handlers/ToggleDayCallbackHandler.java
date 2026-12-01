package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.dto.callback.WeeksCalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.YearMonth;

import static org.example.telegrambotwb.config.bot.BotCommands.TOGGLE_DAYS_PREFIX;

@CallbackMethodAnnotation(TOGGLE_DAYS_PREFIX)
public class ToggleDayCallbackHandler extends DayCallbackHandler{

    protected ToggleDayCallbackHandler(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        WeeksCalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), WeeksCalendarCallbackDto.class);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, callbackData.getYear(), callbackData.getMonth(), (byte) (callbackData.getShowWeekList() == 1 ? 0: 1), callbackQuery.getId());

    }
}
