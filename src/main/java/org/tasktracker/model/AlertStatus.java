package org.tasktracker.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertStatus {
    FAILED("Failed"),
    SUCCEEDED("Succeeded");

    private final String label;

}
