package org.tasktracker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.tasktracker.dto.request.LoginRequest;
import org.tasktracker.dto.response.LoginResponse;
import org.tasktracker.dto.request.RegistrationRequest;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.User;
import org.tasktracker.repository.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor

public class AuthServiceImpl implements AuthService {
    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;
    public void registerUser(RegistrationRequest request) {
        Optional<User> username = userRepository.findByUsername(request.getUsername());
        if (username.isPresent()){
            throw new AppExceptions.ResourceAlreadyExistException("Tài khoản đã tồn tại");
        }
        Optional<User> email = userRepository.findByEmail(request.getEmail());
        if (email.isPresent()){
            throw new AppExceptions.ResourceAlreadyExistException("Email đã tồn tại");
        }
        Optional<User> teleID = userRepository.findByTelegramChatID(request.getTelegramChatId());
        if (teleID.isPresent()){
            throw new AppExceptions.ResourceAlreadyExistException("Telegram ID đã tồn tại");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setTelegramChatID(request.getTelegramChatId());
        userRepository.save(user);
    }
    @Override
    public LoginResponse login(LoginRequest request) {
        Optional<User> user = userRepository.findByUsername(request.getUsername());
        if(user.isEmpty()){
            throw new BadCredentialsException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }

        User user1  = user.get();
        if(!passwordEncoder.matches(request.getPassword(), user1.getPassword())){
            throw new BadCredentialsException("Tên đăng nhập hoặc mật khẩu không chính xác");
        }
        LoginResponse loginResponse = new LoginResponse(
                jwtService.generateToken(user1.getUsername()),
                "Bearer",
                user1.getFirstName(),
                user1.getLastName(),
                user1.getUsername(),
                user1.getEmail(),
                user1.getRole(),
                user1.getTelegramChatID(),
                refreshTokenService.generateRefreshToken(user1.getId()).getToken());



        return loginResponse;
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.deleteRefreshToken(refreshToken);
    }
}
