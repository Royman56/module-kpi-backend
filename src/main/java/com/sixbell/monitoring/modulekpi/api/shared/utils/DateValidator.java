package com.sixbell.monitoring.modulekpi.api.shared.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateValidator {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateValidator() {
        // Utility class - prevent instantiation
    }

    public static boolean isValidDateFormat(String date) {
        if (date == null) {
            return false;
        }
        try {
            LocalDateTime.parse(date, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
