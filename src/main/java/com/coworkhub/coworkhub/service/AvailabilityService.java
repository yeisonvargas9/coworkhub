package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.RoomResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Consulta de salas libres (RF-03). */
public interface AvailabilityService {

    /** Salas activas de la sede, sin reservas que se crucen con el rango, con filtros opcionales. */
    List<RoomResponse> findAvailable(Long locationId, LocalDate date, LocalTime from, LocalTime to,
                                     Integer minCapacity, List<Long> equipmentIds);
}
