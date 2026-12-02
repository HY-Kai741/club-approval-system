package com.club.common;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Dates {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SECOND = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Dates() {
    }

    public static String display(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime().format(DISPLAY);
    }

    public static String second(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime().format(SECOND);
    }

    public static Timestamp parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().replace('T', ' ');
        if (normalized.length() == 16) {
            normalized += ":00";
        }
        return Timestamp.valueOf(LocalDateTime.parse(normalized, SECOND));
    }

    public static String now() {
        return LocalDateTime.now().format(SECOND);
    }
}
