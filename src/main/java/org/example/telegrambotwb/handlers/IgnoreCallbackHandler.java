package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import static org.example.telegrambotwb.config.bot.BotCommands.IGNORE_PREFIX;

@CallbackMethodAnnotation(IGNORE_PREFIX)
public class IgnoreCallbackHandler extends BaseCallbackHandler{


    protected IgnoreCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        super(jsonMapper, telegramCalendar);
    }

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {
        return;
    }
}
