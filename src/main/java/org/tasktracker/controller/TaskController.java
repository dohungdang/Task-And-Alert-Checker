package org.tasktracker.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.tasktracker.dto.request.TaskCreateRequest;
import org.tasktracker.dto.request.TaskFilterRequest;
import org.tasktracker.dto.response.TaskResponse;
import org.tasktracker.model.Task;
import org.tasktracker.service.TaskService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity createTask(@Valid @RequestBody TaskCreateRequest taskCreateRequest) {
        TaskResponse taskResponse = taskService.createTask(taskCreateRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(taskResponse);
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<List<TaskResponse>> getMyTasks() {
        List<TaskResponse> myTasks = taskService.getTaskByUserId();
        return ResponseEntity.ok(myTasks);
    }

    @GetMapping("/{rootTaskId}/history")
    @PreAuthorize("@taskSecurity.canAccessTask(#rootTaskId)")
    public ResponseEntity<List<TaskResponse>> getTaskHistory(@PathVariable String rootTaskId) {
        List<TaskResponse> taskHistory = taskService.getTaskHistory(rootTaskId);
        return ResponseEntity.ok(taskHistory);
    }
    @GetMapping("/{rootTaskId}")
    @PreAuthorize("@taskSecurity.canAccessTask(#rootTaskId)")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable String rootTaskId) {
        TaskResponse taskResponse = taskService.getTaskByRootTaskId(rootTaskId);
        return ResponseEntity.ok(taskResponse);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'MEMBER')")
    public ResponseEntity<Page<TaskResponse>> getTasks(@Valid @ModelAttribute TaskFilterRequest filterRequest) {
        Page<TaskResponse> tasks = taskService.getTasksWithFilter(filterRequest);
        return ResponseEntity.ok(tasks);
    }
    @PutMapping("/{rootTaskId}")
    @PreAuthorize("@taskSecurity.canAccessTask(#rootTaskId)")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable String rootTaskId, @Valid @RequestBody TaskCreateRequest taskCreateRequest) {
        TaskResponse updatedTask = taskService.updateTask(rootTaskId, taskCreateRequest);
        return ResponseEntity.ok(updatedTask);
    }

    @PatchMapping("/{rootTaskId}/status")
    @PreAuthorize("@taskSecurity.isAssignee(#rootTaskId)")
    public ResponseEntity<TaskResponse> updateTaskStatus(@PathVariable String rootTaskId, @RequestParam String status) {
        TaskResponse updatedTask = taskService.updateTaskStatus(rootTaskId, status);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{rootTaskId}")
    @PreAuthorize("@taskSecurity.canAccessTask(#rootTaskId)")
    public ResponseEntity<Void> deleteTask(@PathVariable String rootTaskId) {
        taskService.deleteTask(rootTaskId);
        return ResponseEntity.noContent().build();
    }
}
