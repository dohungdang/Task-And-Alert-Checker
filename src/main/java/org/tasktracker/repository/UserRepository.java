package org.tasktracker.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.tasktracker.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional <User> findByUsername(String username);
    Optional <User> findByTelegramChatID(Long id);
    Optional <User> findByEmail(String email);
    List<User> findAllByUsernameIn(Collection<String> usernames);
    List<User> findAllByIdIn(Collection<Long> ids);

    @Query("SELECT u FROM User u " +
            "where (lower(CONCAT(u.lastName ,' ' ,u.firstName)) " +
            "LIKE lower(concat('%', :query, '%'))" +
            "OR lower(u.username) LIKE lower(concat('%', :query, '%' )))" +
            "AND u.role != org.tasktracker.model.Role.ADMIN")
    List<User> searchUsers(@Param("query") String query, Pageable pageable);
}
