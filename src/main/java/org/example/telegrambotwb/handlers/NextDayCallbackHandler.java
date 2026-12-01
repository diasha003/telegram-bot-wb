package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.dto.callback.WeeksCalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.YearMonth;

import static org.example.telegrambotwb.config.bot.BotCommands.NEXT_PREFIX_DAYS;

@CallbackMethodAnnotation(NEXT_PREFIX_DAYS)
public class NextDayCallbackHandler extends GeneralDayCallbackHandler {


    public NextDayCallbackHandler(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        WeeksCalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), WeeksCalendarCallbackDto.class);
        YearMonth targetDate = YearMonth.of(callbackData.getYear(), callbackData.getMonth()).plusMonths(1);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editDaysCalendar(bot, chatId, messageId, targetDate.getYear(), (byte) targetDate.getMonth().getValue(), callbackData.getShowWeekList(), callbackQuery.getId());


    }
}
