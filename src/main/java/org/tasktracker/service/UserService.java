package org.tasktracker.service;

import org.tasktracker.dto.response.UserMentionResponse;
import org.tasktracker.dto.response.UserResponse;
import org.tasktracker.model.Role;

import java.util.List;

public interface UserService {
    List<UserMentionResponse> getUserMentions(String query);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long userId);

    UserResponse updateUserRole(Long userId, Role role);

    UserResponse resetUserRoleToMember(Long userId);
}
