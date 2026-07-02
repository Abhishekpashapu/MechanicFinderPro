package com.mechanicfinder.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

@Slf4j
public final class DateUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DISPLAY_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private DateUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static String formatDate(LocalDate date) {
        return Objects.nonNull(date) ? date.format(DISPLAY_DATE_FORMATTER) : null;
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return Objects.nonNull(dateTime) ? dateTime.format(DISPLAY_DATE_TIME_FORMATTER) : null;
    }

    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error("Failed to parse date: {}", dateStr, e);
            return null;
        }
    }

    public static LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error("Failed to parse datetime: {}", dateTimeStr, e);
            return null;
        }
    }

    public static boolean isDateInPast(LocalDateTime dateTime) {
        return Objects.nonNull(dateTime) && dateTime.isBefore(LocalDateTime.now());
    }

    public static boolean isDateInFuture(LocalDateTime dateTime) {
        return Objects.nonNull(dateTime) && dateTime.isAfter(LocalDateTime.now());
    }
}
