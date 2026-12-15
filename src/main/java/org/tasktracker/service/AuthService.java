package org.tasktracker.service;

import org.springframework.stereotype.Service;
import org.tasktracker.dto.request.LoginRequest;
import org.tasktracker.dto.response.LoginResponse;
import org.tasktracker.dto.request.RegistrationRequest;

@Service
public interface AuthService {

    public void registerUser(RegistrationRequest request);

    public LoginResponse login(LoginRequest request);

    public void logout(String refreshToken);
}
