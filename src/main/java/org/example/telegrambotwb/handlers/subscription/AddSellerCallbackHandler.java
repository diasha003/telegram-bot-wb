package org.example.telegrambotwb.handlers.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.components.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.handlers.BaseCallbackHandler;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.ADD_SELLER;

@CallbackMethodAnnotation(ADD_SELLER)
public class AddSellerCallbackHandler extends GeneralSubscriptionCallbackHandler {

    private final SubscriptionService subscriptionService;


    protected AddSellerCallbackHandler(MenuSubscription menuSubscription, SubscriptionService subscriptionService) {
        super(menuSubscription);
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

        if (!message.hasText() && !message.getText().matches(".*[a-zA-Zа-яА-Я0-9].*")) {
            myBot.customSendMessage(chatId, "Пожалуйста, отправьте данные текстом");
            myBot.waitForInput(chatId, this);
            return;
        }

        String sellerId = message.getText();

        try {

            Optional<InfoSellerResponseDto> response  = subscriptionService.checkPresenceSeller(sellerId);

            if(response.isEmpty()){
                myBot.customSendMessage(chatId, "Некорректный id селлера. Пришлите ещё раз, пожалуйста");
                myBot.waitForInput(chatId, this);
                return;
            }

            InfoSellerResponseDto seller = response.get();
            Optional<List<Subscription>> savedSubscriptions = subscriptionService.addSubscription(chatId, UUID.fromString(sellerId), seller.getSellerName());

            if(savedSubscriptions.isEmpty()){
                myBot.customSendMessage(chatId, "Подписка на данного селлера уже активна");
                return;
            }

            updateMenuSubscription(bot, chatId, savedSubscriptions.get().stream().collect(Collectors.groupingBy(Subscription::getSellerName)), "Нажмите на тип уведомлений, чтобы подписаться или отписаться. ✅ — подписка активна. Имя селлера — отписаться от него полностью.");

        } catch (Exception e){
            myBot.customSendMessage(chatId, "Сервис временно недоступен, попробуйте позже");
        }



    }
}
