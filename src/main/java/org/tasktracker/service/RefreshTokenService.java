package org.tasktracker.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.dto.response.LoginResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.RefreshToken;
import org.tasktracker.model.User;
import org.tasktracker.repository.RefreshTokenRepository;
import org.tasktracker.repository.UserRepository;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired JWTService jwtService;
    @Transactional
    public RefreshToken generateRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại với id: " + userId));
        RefreshToken refreshToken = refreshTokenRepository.findByUserId(userId)
                .orElseGet(() -> {
                    RefreshToken newToken = new RefreshToken();
                    newToken.setUser(user);
                    return newToken;
                });
        refreshToken.setExpiryDate(Instant.now().plusMillis(86400000)); // 1 day
        refreshToken.setToken(UUID.randomUUID().toString());

        return refreshTokenRepository.save(refreshToken);
    }
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new AppExceptions.AccessDeniedException(" Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại!");
        }
        return token;
    }
    @Transactional
    public void deleteByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("User không tồn tại với id: " + userId));
        refreshTokenRepository.deleteByUser(user);
    }
    @Transactional
    public LoginResponse refreshAccessToken(String refreshTokenStr) {
        return refreshTokenRepository.findByToken(refreshTokenStr)
                .map(this::verifyExpiration) // Tự động xóa & ném lỗi nếu hết hạn
                .map(RefreshToken::getUser)
                .map(user -> {
                    // 1. Sinh Access Token mới bằng JwtService (không qua userService.login)
                    String newAccessToken = jwtService.generateToken(user.getUsername());

                    // 2. Sinh Refresh Token mới (Refresh Token Rotation - Tối ưu bảo mật)
                    RefreshToken newRefreshToken = generateRefreshToken(user.getId());

                    // 3. Trả về LoginResponse
                    return new LoginResponse(
                            newAccessToken,
                            "Bearer",
                            user.getFirstName(),
                            user.getLastName(),
                            user.getUsername(),
                            user.getEmail(),
                            user.getRole(),
                            user.getTelegramChatID(),
                            newRefreshToken.getToken()
                    );
                })
                .orElseThrow(() -> new AppExceptions.AccessDeniedException("Refresh token không tồn tại hoặc không hợp lệ!"));
    }

    @Transactional
    public void deleteRefreshToken(String refreshTokenStr) {
        refreshTokenRepository.deleteByToken(refreshTokenStr);
    }
}
