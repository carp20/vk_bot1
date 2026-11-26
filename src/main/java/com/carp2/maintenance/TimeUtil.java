package com.carp2.maintenance;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class TimeUtil {
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("H:mm");

    private TimeUtil() {}

    /** "9:30", "09:30", "9.30" -> LocalTime. null если не парсится. */
    public static LocalTime parseHHmm(String s) {
        if (s == null) return null;
        String t = s.trim().replace('.', ':');
        try { return LocalTime.parse(t.length() == 4 ? "0" + t : t, HH_MM); }
        catch (DateTimeParseException e) { return null; }
    }

    /** Разница между двумя моментами в часах (может быть отрицательной — это ошибка ввода). */
    public static double hoursBetween(LocalTime from, LocalTime to) {
        return (to.toSecondOfDay() - from.toSecondOfDay()) / 3600.0;
    }

    public static String fmt(double hours) {
        return String.format("%.2f", hours);
    }
}