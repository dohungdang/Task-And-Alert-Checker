package org.tasktracker.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertStatus;

import java.util.List;

public interface AlertAuditLogRepository extends JpaRepository<AlertAuditLog, Long> {
    List<AlertAuditLog> findAllByOrderBySentAtDesc();
    List<AlertAuditLog> findAllByStatusOrderBySentAtDesc(AlertStatus alertStatus, Pageable pageable);
}
