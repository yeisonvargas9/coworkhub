package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.Room;
import com.coworkhub.coworkhub.enums.RoomType;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record RoomResponse(Long id, String name, RoomType type, Integer capacity, BigDecimal hourlyRate,
                           Boolean active, Long locationId, String locationName,
                           List<EquipmentResponse> equipment) {

    public static RoomResponse from(Room r) {
        List<EquipmentResponse> eq = r.getEquipment().stream()
                .sorted(Comparator.comparing(e -> e.getId()))
                .map(EquipmentResponse::from)
                .toList();
        return new RoomResponse(r.getId(), r.getName(), r.getType(), r.getCapacity(), r.getHourlyRate(),
                r.getActive(), r.getLocation().getId(), r.getLocation().getName(), eq);
    }
}
