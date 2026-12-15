package org.tasktracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.tasktracker.model.Task;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    @Query("SELECT DISTINCT t FROM Task t LEFT JOIN t.assignees a " +
            "WHERE t.isActive = true AND (t.createdBy.id = :userId OR a.id = :userId)")
    List<Task> findMyTasksByUserId(@Param("userId") Long userId);

    Optional<Task> findByRootTaskIdAndIsActiveTrue(String rootTaskId);

    List<Task> findByRootTaskIdOrderByVersionDesc(String rootTaskId);
    List<Task> findByIsActiveTrueAndIsAlertedFalseAndDueDateLessThanEqual(LocalDateTime now);
}


