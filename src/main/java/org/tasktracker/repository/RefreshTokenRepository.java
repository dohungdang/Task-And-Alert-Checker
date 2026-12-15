package org.tasktracker.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.tasktracker.model.RefreshToken;
import org.tasktracker.model.User;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    Optional<RefreshToken> findByUserId(Long userId);

    @Modifying(clearAutomatically = true)
    @Transactional
    int deleteByUser(User user);

    void deleteByToken(String token);

}
