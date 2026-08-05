package com.qa.orangehrm.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Generates unique, timestamp-based test data so automated runs never collide
 * with existing records on the shared public demo instance (see risks R-03, R-04, R-09).
 */
public class TestDataGenerator {

    private TestDataGenerator() {
    }

    /** Returns a short, unique numeric suffix based on the current time. */
    public static String uniqueSuffix() {
        return String.valueOf(System.currentTimeMillis()).substring(7); // last 6 digits
    }

    public static String uniqueFirstName() {
        return "QAFirst" + uniqueSuffix();
    }

    public static String uniqueLastName() {
        return "QALast" + uniqueSuffix();
    }

    public static String uniqueUsername() {
        return "qauser" + uniqueSuffix();
    }

    /** A date a fixed number of days from today, formatted as yyyy-MM-dd (OrangeHRM's input format). */
    public static String futureDate(int daysFromToday) {
        return LocalDate.now().plusDays(daysFromToday).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
