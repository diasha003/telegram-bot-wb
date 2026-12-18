package org.example.telegrambotwb.scheduler;

import org.example.telegrambotwb.service.notification.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
public class TriggerJob {

    private final NotificationService notificationService;

    public TriggerJob(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Scheduled(fixedDelay = 30000)
    public void scheduleWork(){
        notificationService.sendNewReportsToSubscribers();
    }
}
