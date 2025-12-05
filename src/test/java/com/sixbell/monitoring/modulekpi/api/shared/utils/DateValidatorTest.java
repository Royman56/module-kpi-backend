package com.sixbell.monitoring.modulekpi.api.shared.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DateValidatorTest {
    @Test
    void isValidDateFormat_shouldReturnTrueForValidDate() {
        assertTrue(DateValidator.isValidDateFormat("2024-07-08 15:30:00"));
    }

    @Test
    void isValidDateFormat_shouldReturnFalseForInvalidDate() {
        assertFalse(DateValidator.isValidDateFormat("2024-07-08T15:30:00")); // wrong separator
        assertFalse(DateValidator.isValidDateFormat("2024/07/08 15:30:00")); // wrong date separator
        assertFalse(DateValidator.isValidDateFormat("2024-07-08")); // missing time
        assertFalse(DateValidator.isValidDateFormat("15:30:00 2024-07-08")); // wrong order
        assertFalse(DateValidator.isValidDateFormat("2024-13-08 15:30:00")); // invalid month
        assertFalse(DateValidator.isValidDateFormat("not-a-date"));
        assertFalse(DateValidator.isValidDateFormat(""));
    }

    @Test
    void isValidDateFormat_shouldReturnFalseForNull() {
        assertFalse(DateValidator.isValidDateFormat(null));
    }

    @Test
    void isValidDateFormat_shouldReturnFalseForEdgeCases() {
        assertFalse(DateValidator.isValidDateFormat("2024-07-08 25:00:00")); // invalid hour
        assertFalse(DateValidator.isValidDateFormat("2024-07-08 23:60:00")); // invalid minute
        assertFalse(DateValidator.isValidDateFormat("2024-07-08 23:59:60")); // invalid second
    }
} 