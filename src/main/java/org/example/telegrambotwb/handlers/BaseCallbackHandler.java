package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;

public abstract class BaseCallbackHandler {

    protected final JsonMapper jsonMapper;
    protected final TelegramCalendar telegramCalendar;

    protected BaseCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar) {
        this.jsonMapper = jsonMapper;
        this.telegramCalendar = telegramCalendar;
    }


    public abstract void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery);

    protected void answerCallback(TelegramLongPollingBot bot, String id) {
        try {
            bot.execute(new AnswerCallbackQuery(id));
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

    protected void sendBytesAsFile(TelegramLongPollingBot bot, Long chatId, byte[] bytes, String fileName, String id){

        ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
        InputFile inputFile = new InputFile(inputStream, fileName);

        SendDocument sendDocument = SendDocument.builder()
                .chatId(chatId)
                .document(inputFile)
                .build();

        try {
            bot.execute(sendDocument);
            answerCallback(bot, id);
        } catch (TelegramApiException e){
            System.out.println(e.getMessage());
        }
    }


    protected void  sendText (TelegramLongPollingBot bot, long chatId, String text, String id){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(text);

        try {
            bot.execute(sendMessage);
            answerCallback(bot, id);
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }

}
