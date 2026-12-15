package org.tasktracker.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.tasktracker.dto.request.UpdateUserRoleRequest;
import org.tasktracker.dto.response.AlertAuditLogResponse;
import org.tasktracker.dto.response.UserResponse;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.service.AlertAuditLogService;
import org.tasktracker.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminController {

    private final UserService userService;
    private final AlertAuditLogService alertAuditLogService;

    public AdminController(UserService userService, AlertAuditLogService alertAuditLogService) {
        this.userService = userService;
        this.alertAuditLogService = alertAuditLogService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request
    ) {
        return ResponseEntity.ok(userService.updateUserRole(userId, request.getRole()));
    }

    @DeleteMapping("/users/{userId}/role")
    public ResponseEntity<UserResponse> resetUserRole(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.resetUserRoleToMember(userId));
    }

    @GetMapping("/alert-logs")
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
}
