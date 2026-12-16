package com.coworkhub.coworkhub.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Parametros de las reglas de reserva (RN-02 y RN-03). Tienen valores por defecto,
 * pero se pueden cambiar en application.properties. Al arrancar se validan (@PostConstruct):
 * si la configuracion no tiene sentido, la aplicacion no inicia.
 */
@Component
public class BookingRules {

    @Value("${coworkhub.booking.min-duration-minutes:30}")
    private int minDurationMinutes;

    @Value("${coworkhub.booking.max-duration-minutes:480}")
    private int maxDurationMinutes;

    @Value("${coworkhub.booking.slot-minutes:30}")
    private int slotMinutes;

    @Value("${coworkhub.booking.min-advance-hours:1}")
    private int minAdvanceHours;

    @PostConstruct
    void validate() {
        if (slotMinutes <= 0 || minDurationMinutes <= 0 || maxDurationMinutes < minDurationMinutes) {
            throw new IllegalStateException("Configuracion de reservas invalida: revise coworkhub.booking.*");
        }
        if (minDurationMinutes % slotMinutes != 0 || maxDurationMinutes % slotMinutes != 0) {
            throw new IllegalStateException("La duracion minima y maxima deben ser multiplos de slot-minutes");
        }
        if (minAdvanceHours < 0) {
            throw new IllegalStateException("min-advance-hours no puede ser negativo");
        }
    }

    public int getMinDurationMinutes() {
        return minDurationMinutes;
    }

    public int getMaxDurationMinutes() {
        return maxDurationMinutes;
    }

    public int getSlotMinutes() {
        return slotMinutes;
    }

    public int getMinAdvanceHours() {
        return minAdvanceHours;
    }
}
