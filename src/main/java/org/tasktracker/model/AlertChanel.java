package org.tasktracker.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertChanel {

    TELEGRAM("Telegram"),
    EMAIL("Email");

    private final String label;
}
