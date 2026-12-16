package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.service.CancellationPolicy;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

/**
 * Politica estandar (RN-08):
 *  - 24 h o mas de anticipacion: sin cargo.
 *  - Entre 24 h y 2 h: se cobra el 50 % del costo de la sala.
 *  - Menos de 2 h, o si ya empezo: no se puede cancelar.
 * Es la politica principal (@Primary): si algun dia hay otra, esta sigue siendo la que se inyecta por defecto.
 */
@Component
@Primary
public class StandardCancellationPolicy implements CancellationPolicy {

    @Value("${coworkhub.cancellation.free-hours:24}")
    private int freeHours;

    @Value("${coworkhub.cancellation.min-hours:2}")
    private int minHours;

    @Value("${coworkhub.cancellation.fee-percent:50}")
    private int feePercent;

    @PostConstruct
    void validate() {
        if (minHours <= 0 || freeHours <= minHours) {
            throw new IllegalStateException("Configuracion invalida: free-hours debe ser mayor que min-hours y min-hours mayor que 0");
        }
        if (feePercent < 0 || feePercent > 100) {
            throw new IllegalStateException("Configuracion invalida: fee-percent debe estar entre 0 y 100");
        }
    }

    @Override
    public BigDecimal calculateFee(Duration timeUntilStart, BigDecimal roomCost) {
        if (timeUntilStart.isNegative() || timeUntilStart.isZero()) {
            throw new BusinessException("RN-08", "La reserva ya empezó, no se puede cancelar");
        }
        long minutes = timeUntilStart.toMinutes();
        if (minutes < minHours * 60L) {
            throw new BusinessException("RN-08",
                    "No se puede cancelar con menos de " + minHours + " horas de anticipación");
        }
        if (minutes >= freeHours * 60L) {
            return BigDecimal.ZERO.setScale(2);
        }
        return roomCost.multiply(BigDecimal.valueOf(feePercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
