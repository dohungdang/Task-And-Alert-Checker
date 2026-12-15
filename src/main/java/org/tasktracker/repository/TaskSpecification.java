package org.tasktracker.repository;

import org.springframework.data.jpa.domain.Specification;
import org.tasktracker.dto.request.TaskFilterRequest;
import org.tasktracker.model.*;

import java.time.LocalDateTime;

public interface TaskSpecification{
    static Specification<Task> isNotDeleted() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isTrue(root.get("isActive"));
    }
    static Specification<Task> hasStatus(TaskStatus status) {
        return (root, query, criteriaBuilder) ->
                status == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("status"), status);
    }
    static Specification<Task> hasPriority(Priority priority) {
        return (root, query, criteriaBuilder) ->
                priority == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("priority"), priority);
    }
    static Specification<Task> canAccessTask(User currentUser) {
        return (root, query, criteriaBuilder) -> {
            if(currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.or(
                    criteriaBuilder.equal(root.get("createdBy"), currentUser),
                    criteriaBuilder.isMember(currentUser, root.get("assignees"))
            );
        };
    }
    static Specification<Task> hasSearchKeyword(String search) {
        return (root, query, criteriaBuilder) -> {
            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction(); // Bỏ qua nếu không truyền từ khóa
            }
            String pattern = "%" + search.trim().toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern)
            );
        };
    }
    static Specification<Task> dueDateBetween(LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, criteriaBuilder) -> {
            if (fromDate != null && toDate != null) {
                return criteriaBuilder.between(root.get("dueDate"), fromDate, toDate);
            }
            if (fromDate != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("dueDate"), fromDate);
            }
            if (toDate != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("dueDate"), toDate);
            }
            return criteriaBuilder.conjunction();
        };
    }
    static Specification<Task> hasAssigneeId(Long assigneeId) {
        return (root, query, criteriaBuilder) -> {
            if (assigneeId == null) {
                return criteriaBuilder.conjunction();
            }
            query.distinct(true);
            return criteriaBuilder.equal(root.join("assignees").get("id"), assigneeId);
        };
    }
    static Specification<Task> hasTagId(Long tagId) {
        return (root, query, criteriaBuilder) -> {
            if (tagId == null) {
                return criteriaBuilder.conjunction();
            }
            query.distinct(true);
            return criteriaBuilder.equal(root.join("tags").get("id"), tagId);
        };
    }
    static Specification<Task> getFilterSpec(TaskFilterRequest request, User currentUser) {
        return Specification.where(isNotDeleted())
                .and(canAccessTask(currentUser))
                .and(hasStatus(request.getStatus()))
                .and(hasPriority(request.getPriority()))
                .and(hasAssigneeId(request.getAssigneeId()))
                .and(hasTagId(request.getTagId()))
                .and(hasSearchKeyword(request.getSearch()))
                .and(dueDateBetween(request.getFromDate(), request.getToDate()));
    }
}
