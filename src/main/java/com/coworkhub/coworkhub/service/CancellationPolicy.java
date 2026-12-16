package com.coworkhub.coworkhub.service;

import java.math.BigDecimal;
import java.time.Duration;

/** Regla uniforme para el cobro de cancelaciones (RN-08). */
public interface CancellationPolicy {

    /**
     * Calcula el cargo de cancelar una reserva.
     *
     * @param timeUntilStart tiempo que falta para que empiece la reserva
     * @param roomCost       costo de la sala de la reserva
     * @return el cargo (0 si la cancelacion es gratuita)
     * @throws com.coworkhub.coworkhub.exception.BusinessException (RN-08) si ya no se puede cancelar
     */
    BigDecimal calculateFee(Duration timeUntilStart, BigDecimal roomCost);
}
