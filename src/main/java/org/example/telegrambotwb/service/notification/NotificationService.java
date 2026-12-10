package org.example.telegrambotwb.service.notification;

import org.aspectj.weaver.ast.Not;
import org.example.telegrambotwb.dto.api.ReportFileResponseDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.notification.Notification;
import org.example.telegrambotwb.entity.subscription.Subscription;
import org.example.telegrambotwb.repository.NotificationRepository;
import org.example.telegrambotwb.service.report.ReportsService;
import org.example.telegrambotwb.service.subscription.SubscriptionService;
import org.springframework.stereotype.Service;

import java.util.*;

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

    public List<Notification> getActualIdNotifications(){

        Map<UUID, List<Subscription>> allSubscriptions = subscriptionService.getAllSubscriptionsGroupedBySellerId();
        List<Notification> notifications = new ArrayList<>();

        allSubscriptions.forEach((sellerId, sellerSubscriptions) -> {

            List<ReportFileResponseDto> allReportsBySeller = reportsService.getAllReportsBySellerId(sellerId.toString());

            if (allReportsBySeller == null || allReportsBySeller.isEmpty()) {
                return;
            }

            findLatestReportByPeriod(allReportsBySeller, "Daily")
                    .ifPresent(report -> notifications.add(
                            new Notification(sellerId, report.getId(), ReportType.DAILY)
                    ));

            findLatestReportByPeriod(allReportsBySeller, "Weekly")
                    .ifPresent(report -> notifications.add(
                            new Notification(sellerId, report.getId(), ReportType.WEEKLY)
                    ));

        });

        return notifications;

        }

    private Optional<ReportFileResponseDto> findLatestReportByPeriod(List<ReportFileResponseDto> reports, String typeReport) {

        return reports.stream()
                .filter(item -> typeReport.equalsIgnoreCase(item.getPeriod()))
                .filter(item -> item.getTimestamp() != null)
                .max(Comparator.comparing(ReportFileResponseDto::getTimestamp));
    }



}
