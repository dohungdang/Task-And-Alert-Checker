package org.tasktracker.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.tasktracker.model.AlertAuditLog;
import org.tasktracker.model.AlertChanel;
import org.tasktracker.model.AlertStatus;
import org.tasktracker.model.Role;
import org.tasktracker.model.Task;
import org.tasktracker.model.User;

public interface AlertAuditLogSpecification {

    static Specification<AlertAuditLog> canAccessLog(User currentUser) {
        return (root, query, cb) -> {
            if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
                return cb.conjunction();
            }
            query.distinct(true);
            Join<AlertAuditLog, Task> taskJoin = root.join("alertTask", JoinType.INNER);
            return cb.or(
                    cb.equal(taskJoin.get("createdBy"), currentUser),
                    cb.isMember(currentUser, taskJoin.get("assignees"))
            );
        };
    }

    static Specification<AlertAuditLog> hasStatus(AlertStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    static Specification<AlertAuditLog> hasChannel(AlertChanel channel) {
        return (root, query, cb) ->
                channel == null ? cb.conjunction() : cb.equal(root.get("chanelAlert"), channel);
    }

    static Specification<AlertAuditLog> hasRootTaskId(String rootTaskId) {
        return (root, query, cb) -> {
            if (rootTaskId == null || rootTaskId.isBlank()) {
                return cb.conjunction();
            }
            Join<AlertAuditLog, Task> taskJoin = root.join("alertTask", JoinType.INNER);
            return cb.equal(taskJoin.get("rootTaskId"), rootTaskId.trim());
        };
    }

    static Specification<AlertAuditLog> buildSpec(
            User currentUser,
            AlertStatus status,
            AlertChanel channel,
            String rootTaskId
    ) {
        return Specification.where(canAccessLog(currentUser))
                .and(hasStatus(status))
                .and(hasChannel(channel))
                .and(hasRootTaskId(rootTaskId));
    }
}
