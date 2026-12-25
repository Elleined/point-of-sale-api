package com.elleined.pointofsaleapi.service.utils;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FormatterTest {

    @Test
    void formatDateWithoutYear_validDateTime_returnsMonthAndDay() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2026, 3, 15, 14, 30);

        // Act
        String formatted = Formatter.formatDateWithoutYear(dateTime);

        // Assert
        assertThat(formatted).isEqualTo("March 15");
    }

    @Test
    void formatTime_afternoonDateTime_returnsTwelveHourFormat() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2026, 3, 15, 14, 5);

        // Act
        String formatted = Formatter.formatTime(dateTime);

        // Assert
        assertThat(formatted).isEqualTo("02:05 PM");
    }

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

    @Test
    void formatDouble_extraDecimals_roundsToTwoPlaces() {
        // Arrange
        double value = 12.3456;

        // Act
        double formatted = Formatter.formatDouble(value);

        // Assert
        assertThat(formatted).isEqualTo(12.35);
    }

    @Test
    void formatImgFileName_nameWithSpaces_replacesSpacesWithUnderscores() {
        // Arrange
        MultipartFile file = new MockMultipartFile("file", "my product image.png", "image/png", new byte[]{1, 2});

        // Act
        String formatted = Formatter.formatImgFileName(file);

        // Assert
        assertThat(formatted).isEqualTo("my_product_image.png");
    }

    @Test
    void formatImgFileName_nullOriginalFilename_throwsNullPointerException() {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn(null);

        // Act
        Throwable thrown = catchThrowable(() -> Formatter.formatImgFileName(file));

        // Assert
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
