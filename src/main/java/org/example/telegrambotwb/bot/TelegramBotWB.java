package org.example.telegrambotwb.bot;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.components.subscription.MenuSubscription;
import org.example.telegrambotwb.config.bot.BotConfig;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.handlers.BaseCallbackHandler;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.example.telegrambotwb.config.bot.BotCommands.*;


@Component
public class TelegramBotWB extends TelegramLongPollingBot {

    private final BotConfig botConfig;

    private final TelegramCalendar telegramCalendar;
    private final MenuSubscription menuSubscription;


    private final SubscriptionService subscriptionService;

    private final Map<String, BaseCallbackHandler> handlers;
    private final Map<Long, BaseCallbackHandler> awaitingInput = new ConcurrentHashMap<>();

    private Integer year;
    private Integer month;

    public TelegramBotWB (BotConfig botConfig, TelegramCalendar telegramCalendar, MenuSubscription menuSubscription, SubscriptionService subscriptionService, List<BaseCallbackHandler> handlerList) {
        this.menuSubscription = menuSubscription;

        this.subscriptionService = subscriptionService;

        this.handlers = handlerList.stream()
                .filter(h -> h.getClass().isAnnotationPresent(CallbackMethodAnnotation.class))
                .collect(Collectors.toMap(
                        h -> h.getClass().getAnnotation(CallbackMethodAnnotation.class).value(),
                        Function.identity(),
                        (existing, replacement) -> {
                            throw new IllegalStateException(existing.getClass().getName());
                        }
                ));

        LocalDate now = LocalDate.now();
        year = now.getYear();
        month = now.getMonth().getValue();

        this.botConfig = botConfig;
        this.telegramCalendar = telegramCalendar;

        try {
            this.execute(new SetMyCommands(LIST_OF_COMMAND, new BotCommandScopeDefault(), null));
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }


    @Override
    public void onUpdateReceived(Update update) {


        if(update.hasMessage()  && update.getMessage().hasText()){

            Long chatId = update.getMessage().getChatId();
            String messageText = update.getMessage().getText();

            if(messageText.startsWith("/")){
                awaitingInput.remove(chatId);
                handleCommand(messageText, chatId);
                return;
            }

            BaseCallbackHandler pendingHandler  = awaitingInput.remove(chatId);
            if (pendingHandler  != null){
                pendingHandler.handleInput(this, update.getMessage());
                return;
            }


            handleCommand(messageText, chatId);

        } else if (update.hasCallbackQuery()){

            awaitingInput.remove(update.getCallbackQuery().getMessage().getChatId());
            handleCallbackQuery(update.getCallbackQuery());

        }

    }



    private void handleCommand(String receivedMessage, long chatId){

        switch (receivedMessage){
            case "/start":
                startCommand(chatId);
                break;
            case "/weeklyreports":
                weeklyReportCommand(chatId);
                break;
            case "/dailyreports":
                dailyReportCommand(chatId);
                break;
            case "/subscribe":
                subscriptionReport(chatId);
                break;
            default:
                System.out.println("unexpected message");
        }

    }

    private void handleCallbackQuery(CallbackQuery callbackQuery){

        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split(":");

        String messageText = parts[0];

        if (handlers.containsKey(messageText)) {
            BaseCallbackHandler handler = handlers.get(messageText);
            handler.handle(this, callbackQuery);
        }

    }


    private void startCommand(long chatId){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);

        String text = """
                        Добро пожаловать!
                        
                        Выберите необходимую команду:
                        
                        /weeklyreports — Еженедельные отчеты
                        /dailyreports — Ежедневные отчеты
                        /subscribe — Подписка на отчеты""";

        sendMessage.setText(text);

        try {
            execute(sendMessage);
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }

    private void weeklyReportCommand(long chatId){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);

        String text = """
                Выберите неделю для построения отчета
                
                """;


        sendMessage.setText(text);
        sendMessage.setReplyMarkup(telegramCalendar.createWeeksCalendar(year, month, 0));

        try {
            execute(sendMessage);
            System.out.println("Reply sent");
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }

    private void dailyReportCommand(long chatId){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);

        String text = """
                Выберите день для построения отчета
                
                """;


        sendMessage.setText(text);
        sendMessage.setReplyMarkup(telegramCalendar.createDaysCalendar(year, month, 0));

        try {
            execute(sendMessage);
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }

    private void subscriptionReport(Long chatId){

        Map<String, List<Subscription>> subscriptions = subscriptionService.hasSubscriptions(chatId);
        SendMessage sendMessage = new SendMessage();

        if (subscriptions.isEmpty()){

            sendMessage.setChatId(chatId);
            sendMessage.setText("У вас нет подписок. Нажмите «Добавить селлера».");
            sendMessage.setReplyMarkup(menuSubscription.createMenuSubscription(subscriptions));

        } else{

            sendMessage.setChatId(chatId);
            String text = "Нажмите на тип уведомлений, чтобы подписаться или отписаться. ✅ — подписка активна. Имя селлера — отписаться от него полностью.";
            sendMessage.setText(text);
            sendMessage.setReplyMarkup(menuSubscription.createMenuSubscription(subscriptions));

        }

        try {
            execute(sendMessage);
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }


    }

    public void waitForInput(Long chatId, BaseCallbackHandler handler){
        awaitingInput.put(chatId, handler);
    }

    public void customSendMessage(Long chatId, String text){

        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(text);

        try {
            execute(sendMessage);
        } catch (TelegramApiException exception){
            System.out.println(exception.getMessage());
        }

    }

    @Override
    public String getBotUsername() {
        return botConfig.getBotName();
    }

    @Override
    public String getBotToken() {
        return botConfig.getToken();
    }
}
