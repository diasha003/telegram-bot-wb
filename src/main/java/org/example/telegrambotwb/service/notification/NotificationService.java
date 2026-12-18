package org.example.telegrambotwb.service.notification;

import org.example.telegrambotwb.bot.TelegramBotWB;
import org.example.telegrambotwb.dto.SubscriptionNotificationDto;
import org.example.telegrambotwb.dto.api.ReportFileResponseDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.repository.NotificationRepository;
import org.example.telegrambotwb.repository.SellerReportSubscriptionRepository;
import org.example.telegrambotwb.service.report.ReportsService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ReportsService reportsService;
    private final TelegramBotWB telegramBotWB;
    private final SellerReportSubscriptionRepository subscriptionRepository;

    private record SellerReportKey(UUID sellerId, ReportType reportType) {}

    public NotificationService(NotificationRepository notificationRepository, ReportsService reportsService, TelegramBotWB telegramBotWB, SellerReportSubscriptionRepository subscriptionRepository) {
        this.notificationRepository = notificationRepository;
        this.reportsService = reportsService;
        this.telegramBotWB = telegramBotWB;
        this.subscriptionRepository = subscriptionRepository;
    }


    public void sendNewReportsToSubscribers(){

        Map<SellerReportKey, List<SubscriptionNotificationDto>> groupedSubscriptions  = subscriptionRepository.findAllSubscriptionsWithLastNotification()
                        .stream()
                        .collect(Collectors.groupingBy(
                                row -> new SellerReportKey(row.sellerId(), row.reportType())
                        ));

        groupedSubscriptions .forEach((key, subscribers) -> {

            try {
                processReportGroup(key, subscribers);
            } catch (Exception e) {
                System.out.println("Ошибка при обработке отчетов для " + key.sellerId() + key.reportType() + e);
            }

        });

    }


    private void processReportGroup(SellerReportKey key, List<SubscriptionNotificationDto> subscribers) {

        if (subscribers == null || subscribers.isEmpty()){
            return;
        }

        ReportFileResponseDto latestReport  = getActualInfoReports(subscribers.getFirst().sellerId(), subscribers.getFirst().reportType());

        if (latestReport == null || latestReport.getId() == null) {
            return;
        }

        boolean anyNeedsReport = subscribers.stream()
                .anyMatch(sub -> !Objects.equals(sub.reportId(), latestReport.getId()));

        if (!anyNeedsReport) {
            return;
        }


        ResponseEntity<byte[]> fileData = reportsService.getFileReport(latestReport.getId());
        byte[] fileBytes = fileData.getBody();
        String filename = fileData.getHeaders().getContentDisposition().getFilename();

        if (fileBytes == null) {
            return;
        }

        boolean atLeastOneSent = false;
        for(SubscriptionNotificationDto subscriber: subscribers){

            if(Objects.equals(subscriber.reportId(), latestReport.getId())){
                continue;
            }

            try {
                sendReportForSubscription(subscriber.chatId(), fileBytes, filename);
                atLeastOneSent = true;

            } catch (Exception e) {
                System.out.println("Не удалось отправить отчет в chatId=" + subscriber.chatId() + e);

            }

        }

        if(atLeastOneSent){
            notificationRepository.upsert(key.sellerId(), latestReport.getId(), key.reportType().toString());
        }


    }

    private ReportFileResponseDto getActualInfoReports (UUID sellerId, ReportType reportType){

        List<ReportFileResponseDto> allReportsBySeller = reportsService.getAllReportsBySellerId(sellerId.toString());

        if (allReportsBySeller == null || allReportsBySeller.isEmpty()) {
            return null;
        }

        return findLatestReportByPeriod(allReportsBySeller, reportType.toString())
                .map(report -> report)
                .orElse(null);


    }


    private Optional<ReportFileResponseDto> findLatestReportByPeriod(List<ReportFileResponseDto> reports, String typeReport) {

        return reports.stream()
                .filter(item -> typeReport.equalsIgnoreCase(item.getPeriod()))
                .filter(item -> item.getTimestamp() != null)
                .max(Comparator.comparing(ReportFileResponseDto::getTimestamp));
    }

    private void sendReportForSubscription(Long chatId, byte[] bytes, String fileName){

        ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
        InputFile inputFile = new InputFile(inputStream, fileName);

        SendDocument sendDocument = SendDocument.builder()
                .chatId(chatId)
                .document(inputFile)
                .build();

        try {
            telegramBotWB.execute(sendDocument);
        } catch (TelegramApiException e){
            System.out.println(e.getMessage());
        }

    }

}
