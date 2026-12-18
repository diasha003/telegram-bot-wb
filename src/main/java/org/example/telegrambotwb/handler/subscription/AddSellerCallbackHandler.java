package org.example.telegrambotwb.handler.subscription;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.component.subscription.MenuSubscription;
import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.subscription.ChatSeller;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.ChatSellerService;
import org.example.telegrambotwb.service.subscription.SellerReportSubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.ADD_SELLER_REPORT_SUBSCRIPTION_PREFIX;

@CallbackMethodAnnotation(ADD_SELLER_REPORT_SUBSCRIPTION_PREFIX)
public class AddSellerCallbackHandler extends BaseSubscriptionMenuCallbackHandler {

    private final SellerReportSubscriptionService sellerReportSubscriptionService;


    protected AddSellerCallbackHandler(MenuSubscription menuSubscription, SellerReportSubscriptionService sellerReportSubscriptionService, ChatSellerService chatSellerService) {
        super(menuSubscription);
        this.sellerReportSubscriptionService = sellerReportSubscriptionService;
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

            Optional<InfoSellerResponseDto> response  = sellerReportSubscriptionService.getSellerById(sellerId);

            if(response.isEmpty()){
                myBot.customSendMessage(chatId, "Некорректный id селлера. Пришлите ещё раз, пожалуйста");
                myBot.waitForInput(chatId, this);
                return;
            }

            InfoSellerResponseDto seller = response.get();
            Optional<List<SellerReportSubscription>> savedSubscriptions = sellerReportSubscriptionService.addSubscriptionAndGetAll(chatId, UUID.fromString(sellerId), seller.getSellerName());

            if(savedSubscriptions.isEmpty()){
                myBot.customSendMessage(chatId, "Подписка на данного селлера уже активна");
                return;
            }

            updateMenuSubscription(bot, chatId, savedSubscriptions.get().stream().collect(Collectors.groupingBy(SellerReportSubscription::getSellerName)), "Нажмите на тип уведомлений, чтобы подписаться или отписаться. ✅ — подписка активна. Имя селлера — отписаться от него полностью.");

        } catch (Exception e){
            System.out.println(e.getMessage());
            myBot.customSendMessage(chatId, "Сервис временно недоступен, попробуйте позже");
        }



    }
}
