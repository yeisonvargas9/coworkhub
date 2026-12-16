package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.RoomResponse;
import com.coworkhub.coworkhub.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Salas libres de una sede en una fecha y rango horario (RF-03). Acceso: cualquier usuario autenticado. */
@RestController
@RequestMapping("/api/disponibilidad")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    /** Ejemplo: /api/disponibilidad?sedeId=1&fecha=2030-06-03&horaInicio=10:00&horaFin=11:00&capacidadMinima=4&equipamientoIds=1,2 */
    @GetMapping
    public List<RoomResponse> findAvailable(
            @RequestParam Long sedeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
            @RequestParam(required = false) Integer capacidadMinima,
            @RequestParam(required = false) List<Long> equipamientoIds) {
        return availabilityService.findAvailable(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
    }
}
