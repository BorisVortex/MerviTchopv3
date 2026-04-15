package com.vortex.mervitchop.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final SimpleDateFormat FMT_FULL =
            new SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRENCH);
    private static final SimpleDateFormat FMT_DATE =
            new SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH);
    private static final SimpleDateFormat FMT_TIME =
            new SimpleDateFormat("HH:mm", Locale.FRENCH);

    public static String formatDate(Date d) {
        if (d == null) return "";
        return FMT_FULL.format(d);
    }

    public static String formatDateOnly(Date d) {
        if (d == null) return "";
        return FMT_DATE.format(d);
    }

    /**
     * Pour les bulles de chat
     */
    public static String formatTime(Date d) {
        if (d == null) return "";
        return FMT_TIME.format(d);
    }

    public static String formatDate(String iso) {
        if (iso == null || iso.length() < 10) return "";
        try {
            SimpleDateFormat in =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date d = in.parse(iso);
            return d != null ? FMT_FULL.format(d) : iso.substring(0, 10);
        } catch (Exception e) {
            return iso.substring(0, Math.min(10, iso.length()));
        }
    }
}