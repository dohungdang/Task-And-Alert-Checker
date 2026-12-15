package org.tasktracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.tasktracker.model.Role;

@Getter
@AllArgsConstructor
@NoArgsConstructor

public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private Role role;
    private Long telegramChatId;
    private String refreshToken;
}
