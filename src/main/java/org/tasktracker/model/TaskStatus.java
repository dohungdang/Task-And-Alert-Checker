package org.tasktracker.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskStatus {
    TODO("Chưa làm"),
    IN_PROGRESS("Đang làm"),
    DONE("Hoàn thành"),
    CANCELLED("Hủy bỏ");

    private final String label;
}