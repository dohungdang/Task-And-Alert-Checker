package org.tasktracker.service;

import org.springframework.stereotype.Service;
import org.tasktracker.dto.response.UserMentionResponse;

import java.util.List;

@Service
public interface UserService {
    public List<UserMentionResponse> getUserMentions(String query);
}
