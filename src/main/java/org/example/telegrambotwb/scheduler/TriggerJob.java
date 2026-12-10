package org.example.telegrambotwb.scheduler;

import org.example.telegrambotwb.entity.notification.Notification;
import org.example.telegrambotwb.service.notification.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TriggerJob {

    private final NotificationService notificationService;

    public TriggerJob(NotificationService notificationService) {
        this.notificationService = notificationService;
    }


    @Scheduled(fixedDelay = 30000)
    public void scheduleWork(){

        notificationService.insertOrUpdateActualNotifications();

//        List<Notification> notifications = notificationService.getActualIdNotifications();
//
//        for(Notification notification: notifications){
//
//            System.out.println(notification.getReportId() + " + " + notification.getReportType() + " + " + notification.getSellerId());
//
//        }

    }
}
