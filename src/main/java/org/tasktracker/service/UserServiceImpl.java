package org.tasktracker.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.dto.response.UserMentionResponse;
import org.tasktracker.dto.response.UserResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.Role;
import org.tasktracker.model.User;
import org.tasktracker.repository.UserRepository;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public List<UserMentionResponse> getUserMentions(String query) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Bạn chưa đăng nhập!");
        }
        Pageable pageable = PageRequest.of(0, 5,
                Sort.by("lastName").ascending()
                        .and(Sort.by("firstName").ascending()));
        List<User> users = userRepository.searchUsers(query, pageable);
        return users.stream().map(this::mapToUserMentionResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll(Sort.by("id").ascending()).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy User với id: " + userId));
        return UserResponse.from(user);
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, Role role) {
        if (role == null) {
            throw new AppExceptions.BadRequestException("Vai trò (role) không được để trống");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy User với id: " + userId));
        user.setRole(role);
        return UserResponse.from(userRepository.save(user));
    }

    private UserMentionResponse mapToUserMentionResponse(User user) {
        return new UserMentionResponse(user);
    }
}
