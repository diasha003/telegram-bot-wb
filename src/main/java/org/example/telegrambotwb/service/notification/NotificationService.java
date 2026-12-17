package org.example.telegrambotwb.service.notification;

import jakarta.transaction.Transactional;
import org.example.telegrambotwb.dto.SubscriptionNotificationDto;
import org.example.telegrambotwb.dto.api.ReportFileResponseDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.notification.Notification;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.repository.NotificationRepository;
import org.example.telegrambotwb.service.report.ReportsService;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SubscriptionService subscriptionService;
    private final ReportsService reportsService;

    public NotificationService(NotificationRepository notificationRepository, SubscriptionService subscriptionService, ReportsService reportsService) {
        this.notificationRepository = notificationRepository;
        this.subscriptionService = subscriptionService;
        this.reportsService = reportsService;
    }


    public void getAllInfoNotifications(){

        List<SubscriptionNotificationDto> records = notificationRepository.findAllWithSubscription();

        for(SubscriptionNotificationDto record: records){

            Notification toSave = getActualIdReports(record.sellerId(), record.reportType());

            if (record.reportId() != null){

                if(record.reportId() == toSave.getReportId()){
                    return;
                } else{
                    notificationRepository.upsert(record.sellerId(), toSave.getReportId(), record.reportType().toString());
                    // и отправка отчета
                    return;
                }


            } else{

                if(toSave != null){
                    notificationRepository.save(toSave);
                    //и отправка отчета
                    return;
                }
            }

            System.out.println(record.chatId() + " " + record.reportType() + " " + record.sellerId() + " " + record.reportId());
        }


    }


    private Notification getActualIdReports (UUID sellerId, ReportType reportType){

        List<ReportFileResponseDto> allReportsBySeller = reportsService.getAllReportsBySellerId(sellerId.toString());

        if (allReportsBySeller == null || allReportsBySeller.isEmpty()) {
            return null;
        }

        return findLatestReportByPeriod(allReportsBySeller, reportType.toString())
                .map(report -> new Notification(sellerId, report.getId(), reportType))
                .orElse(null);


    }


    private Optional<ReportFileResponseDto> findLatestReportByPeriod(List<ReportFileResponseDto> reports, String typeReport) {

        return reports.stream()
                .filter(item -> typeReport.equalsIgnoreCase(item.getPeriod()))
                .filter(item -> item.getTimestamp() != null)
                .max(Comparator.comparing(ReportFileResponseDto::getTimestamp));
    }


}
