package org.example.telegrambotwb.entity.subscription;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.telegrambotwb.entity.ReportType;

import java.util.UUID;

@Table(name = "seller_report_subscription")
@Entity
public class SellerReportSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Column(name = "chat_id", nullable = false)
    @NotNull
    private Long chatId;

    @Getter
    @Column(name = "seller_id", nullable = false)
    @NotNull
    private UUID sellerId;

    @Getter
    @Column(name = "seller_name", nullable = false)
    @NotNull
    private String sellerName;

    @Setter
    @Getter
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    private ReportType reportType;


    public SellerReportSubscription() {
    }

    public SellerReportSubscription(Long id, Long chatId, UUID sellerId, String sellerName, ReportType reportType) {
        this.id = id;
        this.chatId = chatId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.reportType = reportType;
    }

    public SellerReportSubscription(Long chatId, UUID sellerId, String sellerName, ReportType reportType) {;
        this.chatId = chatId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.reportType = reportType;
    }

}
