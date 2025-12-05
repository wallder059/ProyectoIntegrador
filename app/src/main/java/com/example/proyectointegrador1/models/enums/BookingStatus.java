package com.example.proyectointegrador1.models.enums;

/**
 * Enum que coincide con BookingStatus del backend C#
 * Valores: Pending, Confirmed, Canceled, Finished
 */
public enum BookingStatus {
    Pending,
    Confirmed,
    Canceled,
    Finished;

    /**
     * Convierte un string del backend a BookingStatus
     */
    public static BookingStatus fromString(String value) {
        if (value == null) return null;
        try {
            return BookingStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            // Si no coincide exactamente, intentar con case insensitive
            for (BookingStatus status : BookingStatus.values()) {
                if (status.name().equalsIgnoreCase(value)) {
                    return status;
                }
            }
            return null;
        }
    }

    /**
     * Convierte BookingStatus a string para el backend
     */
    public String toString() {
        return this.name();
    }
}
