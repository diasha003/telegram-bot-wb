package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;

public abstract class BaseCallbackHandler {

    public abstract void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery);

    public void handleInput(TelegramLongPollingBot bot, Message message){

    }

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
