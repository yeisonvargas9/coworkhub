package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.AdditionalService;

import java.math.BigDecimal;

public record AdditionalServiceResponse(Long id, String name, BigDecimal unitPrice) {

    public static AdditionalServiceResponse from(AdditionalService s) {
        return new AdditionalServiceResponse(s.getId(), s.getName(), s.getUnitPrice());
    }
}
