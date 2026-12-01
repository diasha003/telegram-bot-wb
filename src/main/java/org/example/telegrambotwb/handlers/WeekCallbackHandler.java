package org.example.telegrambotwb.handlers;

import org.example.telegrambotwb.components.calendar.TelegramCalendar;
import org.example.telegrambotwb.config.bot.BotCommands;
import org.example.telegrambotwb.dto.callback.CalendarWeekPeriodCallbackDto;
import org.example.telegrambotwb.handlers.base.CallbackMethodAnnotation;
import org.example.telegrambotwb.service.report.ReportsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import tools.jackson.databind.json.JsonMapper;

import static org.example.telegrambotwb.config.bot.BotCommands.WEEK_PREFIX;

@CallbackMethodAnnotation(WEEK_PREFIX)
public class WeekCallbackHandler extends GeneralWeekCallbackHandler{

    private final ReportsService reportsService;

    protected WeekCallbackHandler(JsonMapper jsonMapper, TelegramCalendar telegramCalendar, ReportsService reportsService) {
        super(jsonMapper, telegramCalendar);
        this.reportsService = reportsService;
    }


    @Override
    public void handle(TelegramLongPollingBot bot, CallbackQuery callbackQuery) {

        Long chatId = callbackQuery.getMessage().getChatId();
        String callbackDataStr = callbackQuery.getData();
        String[] parts = callbackDataStr.split("_");
        String payload = parts[parts.length - 1];

        CalendarWeekPeriodCallbackDto dto = CalendarWeekPeriodCallbackDto.fromBase64(payload);
        ResponseEntity<byte[]> fileData = reportsService.getWeeklyReport(dto);

        if (fileData.getStatusCode() == HttpStatus.NOT_FOUND){

            String message = "Отчёт за период %s — %s не найден"
                    .formatted(dto.getDateFrom(), dto.getDateTo());

            sendText(bot,chatId, message, callbackQuery.getId());
            return;

        }

        sendBytesAsFile(bot, chatId, fileData.getBody(), fileData.getHeaders().getContentDisposition().getFilename(), callbackQuery.getId());

    }
}
