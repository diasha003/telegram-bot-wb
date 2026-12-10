package org.example.telegrambotwb.handler.calendar;

import org.example.telegrambotwb.handler.BaseCallbackHandler;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static org.example.telegrambotwb.config.bot.BotCommands.IGNORE_PREFIX;

@CallbackMethodAnnotation(IGNORE_PREFIX)
public class IgnoreCallbackHandler extends BaseCallbackHandler {

    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {
        return;
    }
}
