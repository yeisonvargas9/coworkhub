package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.ConsumptionResponse;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Consumo mensual de horas de un miembro (RF-10). */
public interface ConsumptionService {

    /** Consumo de un mes con formato yyyy-MM. Si month es null, se usa el mes actual. */
    ConsumptionResponse getConsumption(Long memberId, String month);

    /** Horas que el miembro ya consumio en ese mes. */
    BigDecimal usedHours(Long memberId, YearMonth month);
}
