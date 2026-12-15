package org.tasktracker.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.tasktracker.dto.response.UserMentionResponse;
import org.tasktracker.model.User;
import org.tasktracker.repository.UserRepository;

import java.util.List;


@Service
public class UserServiceImpl implements UserService{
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

    private UserMentionResponse mapToUserMentionResponse(User user) {
        return new UserMentionResponse(user);
    }
}
