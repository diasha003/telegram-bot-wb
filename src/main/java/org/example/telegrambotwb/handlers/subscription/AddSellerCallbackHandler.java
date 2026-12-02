package org.example.telegrambotwb.handlers.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.handlers.BaseCallbackHandler;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.Optional;

import static org.example.telegrambotwb.config.bot.BotCommands.ADD_SELLER;

@CallbackMethodAnnotation(ADD_SELLER)
public class AddSellerCallbackHandler extends BaseCallbackHandler {

    private final SubscriptionService subscriptionService;

    public AddSellerCallbackHandler(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }


    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        sendText(bot, callbackQuery.getMessage().getChatId(), "Пришлите id селлера", callbackQuery.getId());

        if (bot instanceof TelegramBotWB myBot){
            ((TelegramBotWB) bot).waitForInput(callbackQuery.getMessage().getChatId(), this);
        }

    }


    @Override
    public void handleInput(TelegramLongPollingBot bot, Message message) {

        Long chatId = message.getChatId();

        if (!(bot instanceof TelegramBotWB myBot)) {
            return;
        }

        if (message.hasText() && message.getText().matches(".*[a-zA-Zа-яА-Я0-9].*")) {

            String text = message.getText();

            try {

                Optional<InfoSellerResponseDto> response  = subscriptionService.checkPresenceSeller(text);
                //InfoSellerResponseDto seller = response.get();

            } catch (Exception e){

                System.out.println(e.getMessage());
                myBot.customSendMessage(chatId, "Некорректный id селлера. Пришлите ещё раз, пожалуйста");
                myBot.waitForInput(chatId, this);
            }



        } else {

            myBot.customSendMessage(chatId, "Пожалуйста, отправьте данные текстом");
            myBot.waitForInput(chatId, this);

        }
    }
}
