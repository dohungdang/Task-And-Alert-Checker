package org.tasktracker.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.tasktracker.dto.response.AlertAuditLogResponse;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.service.AlertAuditLogService;

@RestController
@RequestMapping("/api/v1/alert-logs")
@Validated
public class AlertAuditLogController {

    private final AlertAuditLogService alertAuditLogService;

    public AlertAuditLogController(AlertAuditLogService alertAuditLogService) {
        this.alertAuditLogService = alertAuditLogService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'MEMBER')")
    public ResponseEntity<Page<AlertAuditLogResponse>> getAlertAuditLogs(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) AlertChanel channel,
            @RequestParam(required = false) String rootTaskId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return ResponseEntity.ok(
                alertAuditLogService.getAlertAuditLogs(status, channel, rootTaskId, page, size)
        );
    }

    @GetMapping("/task/{rootTaskId}")
    @PreAuthorize("@taskSecurity.canAccessTask(#rootTaskId)")
    public ResponseEntity<Page<AlertAuditLogResponse>> getTaskAlertLogs(
            @PathVariable String rootTaskId,
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) AlertChanel channel,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return ResponseEntity.ok(
                alertAuditLogService.getTaskAlertLogs(rootTaskId, status, channel, page, size)
        );
    }
}
