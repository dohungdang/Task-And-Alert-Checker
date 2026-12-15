package org.tasktracker.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Priority {
    LOW("thấp"),
    MEDIUM("trung bình"),
    HIGH("cao"),
    CRITICAL("ngay lập tức");

    private final String label;
}