package org.tasktracker.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertStatus;

import java.util.List;

public interface AlertAuditLogRepository extends JpaRepository<AlertAuditLog, Long>, JpaSpecificationExecutor<AlertAuditLog> {
    List<AlertAuditLog> findAllByOrderBySentAtDesc();
    List<AlertAuditLog> findAllByStatusOrderBySentAtDesc(AlertStatus alertStatus, Pageable pageable);
}
