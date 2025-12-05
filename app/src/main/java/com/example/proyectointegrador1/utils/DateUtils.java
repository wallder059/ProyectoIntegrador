package com.example.proyectointegrador1.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Utilidades para formatear fechas para la API
 */
public class DateUtils {
    private static final String ISO_8601_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    private static final String ISO_8601_FORMAT_NO_MS = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private static final SimpleDateFormat ISO_FORMATTER;
    private static final SimpleDateFormat ISO_FORMATTER_NO_MS;

    static {
        ISO_FORMATTER = new SimpleDateFormat(ISO_8601_FORMAT, Locale.US);
        ISO_FORMATTER.setTimeZone(TimeZone.getTimeZone("UTC"));
        
        ISO_FORMATTER_NO_MS = new SimpleDateFormat(ISO_8601_FORMAT_NO_MS, Locale.US);
        ISO_FORMATTER_NO_MS.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Convierte una Date a string ISO 8601 para usar en query parameters de la API
     */
    public static String toIso8601String(Date date) {
        if (date == null) return null;
        return ISO_FORMATTER.format(date);
    }

    /**
     * Convierte una Date a string ISO 8601 sin milisegundos
     */
    public static String toIso8601StringNoMs(Date date) {
        if (date == null) return null;
        return ISO_FORMATTER_NO_MS.format(date);
    }

    /**
     * Parsea un string ISO 8601 a Date
     */
    public static Date fromIso8601String(String dateString) {
        if (dateString == null || dateString.isEmpty()) return null;
        try {
            // Intentar con milisegundos primero
            try {
                return ISO_FORMATTER.parse(dateString);
            } catch (java.text.ParseException e) {
                // Intentar sin milisegundos
                return ISO_FORMATTER_NO_MS.parse(dateString);
            }
        } catch (java.text.ParseException e) {
            return null;
        }
    }
}
