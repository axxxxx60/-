package com.example.countdown;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class DateUtils {
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    private DateUtils() {
    }

    public static String formatDate(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        return formatter().format(calendar.getTime());
    }

    public static long daysUntil(String date) {
        try {
            Calendar today = Calendar.getInstance();
            clearTime(today);

            Date parsed = formatter().parse(date);
            Calendar target = Calendar.getInstance();
            target.setTime(parsed);
            clearTime(target);

            long diff = target.getTimeInMillis() - today.getTimeInMillis();
            return TimeUnit.MILLISECONDS.toDays(diff);
        } catch (ParseException exception) {
            return 0;
        }
    }

    public static Calendar reminderTime(String date) {
        try {
            Date parsed = formatter().parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(parsed);
            calendar.set(Calendar.HOUR_OF_DAY, 9);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar;
        } catch (ParseException exception) {
            return null;
        }
    }

    private static SimpleDateFormat formatter() {
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        format.setLenient(false);
        return format;
    }

    private static void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }
}
