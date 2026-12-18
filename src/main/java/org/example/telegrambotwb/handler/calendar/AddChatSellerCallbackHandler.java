package org.example.telegrambotwb.handler.calendar;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.component.calendar.TelegramCalendar;
import org.example.telegrambotwb.dto.api.InfoSellerResponseDto;
import org.example.telegrambotwb.entity.subscription.ChatSeller;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.example.telegrambotwb.handler.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.ChatSellerService;
import org.example.telegrambotwb.service.subscription.SellerReportSubscriptionService;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.ADD_CHAT_SELLER_SUBSCRIPTION_PREFIX;

@CallbackMethodAnnotation(ADD_CHAT_SELLER_SUBSCRIPTION_PREFIX)
public class AddChatSellerCallbackHandler  extends BaseWeekCallbackHandler{

    private final ChatSellerService chatSellerService;
    private final SellerReportSubscriptionService sellerReportSubscriptionService;
    private final TelegramCalendar telegramCalendar;

    protected AddChatSellerCallbackHandler(TelegramCalendar telegramCalendar, ChatSellerService chatSellerService, SellerReportSubscriptionService sellerReportSubscriptionService, TelegramCalendar telegramCalendar1) {
        super(telegramCalendar);
        this.chatSellerService = chatSellerService;
        this.sellerReportSubscriptionService = sellerReportSubscriptionService;
        this.telegramCalendar = telegramCalendar1;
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


            Optional<List<ChatSeller>> savedSubscriptions = chatSellerService.addChatSellerSubscriptionAndGetAll(chatId, UUID.fromString(sellerId), seller.getSellerName());

            if(savedSubscriptions.isEmpty()){
                myBot.customSendMessage(chatId, "Подписка на данного селлера уже активна");
                return;
            }

            updateListChatSellerSubscription(bot, chatId, savedSubscriptions.get(), "Нажмите на имя селлера или добавьте нового, по которому необходимо сделать отчёт.\n" +
                    "❌ - отписаться от селлера.");

        } catch (Exception e){
            System.out.println(e.getMessage());
            myBot.customSendMessage(chatId, "Сервис временно недоступен, попробуйте позже");
        }



    }


    private void updateListChatSellerSubscription (TelegramLongPollingBot bot, Long chatId, List<ChatSeller> updateListSubscription, String textMessage ){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(textMessage);
        sendMessage.setReplyMarkup(telegramCalendar.createListChatSellerSubscriptions(updateListSubscription));

        try {
            bot.execute(sendMessage);
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }

    }


}
