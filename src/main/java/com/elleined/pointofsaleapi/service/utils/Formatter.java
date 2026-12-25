package com.elleined.pointofsaleapi.service.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public interface Formatter {
    DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);

    static String formatDate(LocalDate orderDate) {
        return DATE_FORMATTER.format(orderDate);
    }

    static String formatDate(LocalDateTime orderDate) {
        return formatDate(orderDate.toLocalDate());
    }
}