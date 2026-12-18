package org.example.telegrambotwb.entity.notification;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import org.example.telegrambotwb.entity.ReportType;

import java.util.UUID;

@Table(name = "notifications",
        uniqueConstraints = {
        @UniqueConstraint(
                name = "uf_notifications_seller_id_type",
                columnNames = {"seller_id", "type"}
        )}
)
@Entity
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(name = "seller_id", nullable = false)
    @NotNull
    private UUID sellerId;

    @Column(name = "report_id", nullable = false)
    @NotNull
    private UUID reportId;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    private ReportType reportType;

    public Notification () {

    }

    public Notification(Long id, UUID sellerId, UUID reportId, ReportType reportType) {
        this.Id = id;
        this.sellerId = sellerId;
        this.reportId = reportId;
        this.reportType = reportType;
    }

    public Notification(UUID sellerId, UUID reportId, ReportType reportType) {
        this.sellerId = sellerId;
        this.reportId = reportId;
        this.reportType = reportType;
    }

}
