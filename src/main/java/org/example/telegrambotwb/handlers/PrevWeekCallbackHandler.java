package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.dto.callback.WeeksCalendarCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import java.time.YearMonth;

import static org.example.telegrambotwb.config.bot.BotCommands.PREV_PREFIX_WEEKS;

@CallbackMethodAnnotation(PREV_PREFIX_WEEKS)
public class PrevWeekCallbackHandler extends GeneralWeekCallbackHandler {

    public PrevWeekCallbackHandler(JsonMapper jsonMapper){
        super(jsonMapper);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        WeeksCalendarCallbackDto callbackData = jsonMapper.readValue(callbackQuery.getData(), WeeksCalendarCallbackDto.class);
        YearMonth targetDate = YearMonth.of(callbackData.getYear(), callbackData.getMonth()).minusMonths(1);

        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        editWeeksCalendar(bot, chatId, messageId, targetDate.getYear(), (byte) targetDate.getMonth().getValue(), callbackData.getShowWeekList(), callbackQuery.getId());

    }
}
