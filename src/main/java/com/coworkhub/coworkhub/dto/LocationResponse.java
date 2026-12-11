package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.Location;

import java.time.LocalTime;

public record LocationResponse(Long id, String name, String city, String address,
                               LocalTime openingTime, LocalTime closingTime) {

    public static LocationResponse from(Location l) {
        return new LocationResponse(l.getId(), l.getName(), l.getCity(), l.getAddress(),
                l.getOpeningTime(), l.getClosingTime());
    }
}
