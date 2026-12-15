package org.tasktracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "alert_audit_logs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlertAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task alertTask;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User sentToUser;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "channel", nullable = false)
    @Enumerated(EnumType.STRING)
    private AlertChanel chanelAlert;

    @Column(name = "status",nullable = false)
    @Enumerated(EnumType.STRING)
    private AlertStatus status;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "message_content", columnDefinition = "TEXT")
    private String messageContent;
}
