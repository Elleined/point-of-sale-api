package com.elleined.pointofsaleapi.service.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FormatterTest {

    @Test
    void formatDate_localDate_returnsMonthDayYear() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 25);

        // Act
        String formatted = Formatter.formatDate(date);

        // Assert
        assertThat(formatted).isEqualTo("December 25, 2026");
    }

    @Test
    void formatDate_localDateTime_returnsMonthDayYear() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2026, 7, 4, 9, 0);

        // Act
        String formatted = Formatter.formatDate(dateTime);

        // Assert
        assertThat(formatted).isEqualTo("July 4, 2026");
    }
}
