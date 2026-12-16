package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.BookingItem;

import java.math.BigDecimal;

public record BookingItemResponse(Long serviceId, String serviceName, Integer quantity,
                                  BigDecimal appliedUnitPrice, BigDecimal subtotal) {

    public static BookingItemResponse from(BookingItem i) {
        return new BookingItemResponse(i.getAdditionalService().getId(), i.getAdditionalService().getName(),
                i.getQuantity(), i.getAppliedUnitPrice(),
                i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
    }
}
