package org.tasktracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.tasktracker.model.Tag;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
