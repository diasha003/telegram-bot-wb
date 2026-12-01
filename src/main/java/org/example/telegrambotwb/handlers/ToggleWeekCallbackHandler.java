package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.callback.CalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import static org.example.telegrambotwb.config.bot.BotCommands.TOGGLE_WEEKS_PREFIX;

@CallbackMethodAnnotation(TOGGLE_WEEKS_PREFIX)
public class ToggleWeekCallbackHandler extends GeneralWeekCallbackHandler {


    protected ToggleWeekCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        super(jsonMapper, telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        CalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), CalendarCallbackDto.class);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editWeeksCalendar(bot, chatId, messageId, callbackData.getYear(), callbackData.getMonth(), (byte) (callbackData.getShowWeekList() == 1 ? 0: 1), callbackQuery.getId());

    }
}
