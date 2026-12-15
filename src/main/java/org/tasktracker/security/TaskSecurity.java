package org.tasktracker.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.tasktracker.model.Task;
import org.tasktracker.repository.TaskRepository;
import org.tasktracker.repository.UserRepository;

@Component("taskSecurity")
public class TaskSecurity {
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;
    public boolean canAccessTask(String rootTaskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isAdminOrManager = authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority ->
                            grantedAuthority.getAuthority().equals("ROLE_ADMIN")
                                    || grantedAuthority.getAuthority().equals("ADMIN")
                                    || grantedAuthority.getAuthority().equals("ROLE_MANAGER")
                                    || grantedAuthority.getAuthority().equals("MANAGER")
                    );

            if (isAdminOrManager) {
                return true;
            }
        }
        Task task = taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId).orElse(null);
        if (task == null) {
            return false;
        }
        if ((task.getCreatedBy() != null && task.getCreatedBy().getUsername().equals(authentication.getName()))
                || (task.getAssignees() != null && task.getAssignees().stream()
                .anyMatch(assignee -> assignee.getUsername().equals(authentication.getName())))) {
            return true;
        }
        return false;
    }
    public boolean isAssignee(String rootTaskId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isAdminOrManager = authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority ->
                            grantedAuthority.getAuthority().equals("ROLE_ADMIN")
                                    || grantedAuthority.getAuthority().equals("ADMIN")
                            || grantedAuthority.getAuthority().equals("ROLE_MANAGER")
                                    || grantedAuthority.getAuthority().equals("MANAGER")
                    );

            if (isAdminOrManager) {
                return true;
            }
        }
        Task task = taskRepository.findByRootTaskIdAndIsActiveTrue(rootTaskId).orElse(null);
        if (task == null) {
            return false;
        }
        if (task.getAssignees() != null && task.getAssignees().stream()
                .anyMatch(assignee -> assignee.getUsername().equals(authentication.getName()))) {
            return true;
        }
        return false;
    }
}
