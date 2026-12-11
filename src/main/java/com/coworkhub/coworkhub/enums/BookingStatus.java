package com.coworkhub.coworkhub.enums;

/**
 * Estado de una reserva (RN-09): PENDING -> CONFIRMED -> COMPLETED, o PENDING/CONFIRMED -> CANCELLED.
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED
}
