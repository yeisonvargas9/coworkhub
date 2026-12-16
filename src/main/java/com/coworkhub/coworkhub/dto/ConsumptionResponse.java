package com.coworkhub.coworkhub.dto;

import java.math.BigDecimal;

/** Consumo mensual de un miembro (RF-10): horas incluidas, usadas, restantes y excedentes. */
public record ConsumptionResponse(Long memberId, String planName, String month, Integer includedHours,
                                  BigDecimal usedHours, BigDecimal remainingHours, BigDecimal overageHours) {
}
