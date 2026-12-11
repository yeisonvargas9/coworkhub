package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.Equipment;

public record EquipmentResponse(Long id, String name) {

    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getName());
    }
}
