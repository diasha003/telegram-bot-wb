package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.dto.callback.WeeksCalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.example.telegrambotwb.config.bot.BotCommands.CANCEL_PREFIX_DAYS;

@CallbackMethodAnnotation(CANCEL_PREFIX_DAYS)
public class CancelDayCallbackHandler extends GeneralDayCallbackHandler {


    protected CancelDayCallbackHandler(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        LocalDate now = LocalDate.now();
        short year = (short) now.getYear();
        byte month = (byte) now.getMonth().getValue();

        WeeksCalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), WeeksCalendarCallbackDto.class);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, year, (byte) month, callbackData.getShowWeekList(), callbackQuery.getId());

    }
}
