package org.tasktracker.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.dto.response.AlertAuditLogResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.model.Task;
import org.tasktracker.model.User;
import org.tasktracker.repository.AlertAuditLogRepository;
import org.tasktracker.repository.AlertAuditLogSpecification;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;

@Service
public class AlertAuditLogService {

    private final AlertAuditLogRepository alertAuditLogRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public AlertAuditLogService(
            AlertAuditLogRepository alertAuditLogRepository,
            UserRepository userRepository,
            TaskRepository taskRepository
    ) {
        this.alertAuditLogRepository = alertAuditLogRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public Page<AlertAuditLogResponse> getAlertAuditLogs(
            AlertStatus status,
            AlertChanel channel,
            String rootTaskId,
            int page,
            int size
    ) {
        User currentUser = getCurrentAuthenticatedUser();
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "sentAt")
        );
        Specification<AlertAuditLog> spec = AlertAuditLogSpecification.buildSpec(
                currentUser, status, channel, rootTaskId
        );
        return alertAuditLogRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<AlertAuditLogResponse> getTaskAlertLogs(
            String rootTaskId,
            AlertStatus status,
            AlertChanel channel,
            int page,
            int size
    ) {
        taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Task: " + rootTaskId));
        return getAlertAuditLogs(status, channel, rootTaskId, page, size);
    }

    private User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException(
                        "Không tìm thấy thông tin người dùng: " + username));
    }

    private AlertAuditLogResponse mapToResponse(AlertAuditLog logEntity) {
        Task task = logEntity.getAlertTask();
        User user = logEntity.getSentToUser();

        return new AlertAuditLogResponse(
                logEntity.getId(),
                task != null ? task.getRootTaskId() : null,
                task != null ? task.getTitle() : null,
                user != null ? user.getUsername() : null,
                logEntity.getSentAt(),
                logEntity.getChanelAlert(),
                logEntity.getStatus(),
                logEntity.getMessageContent(),
                logEntity.getErrorMessage(),
                user != null ? user.getEmail() : null,
                user != null && user.getTelegramChatID() != null ? String.valueOf(user.getTelegramChatID()) : null
        );
    }
}
