package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.RoomRequest;
import com.coworkhub.coworkhub.dto.RoomResponse;
import com.coworkhub.coworkhub.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints de salas (RF-01). La lista acepta ?sedeId=. Acceso: GET autenticado; POST, PUT y DELETE solo ADMIN (se aplica en el Bloque 4). */
@RestController
@RequestMapping("/api/salas")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomResponse> findAll(@RequestParam(required = false) Long sedeId) {
        return roomService.findAll(sedeId);
    }

    @GetMapping("/{id}")
    public RoomResponse findById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return roomService.create(request);
    }

    @PutMapping("/{id}")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }
}
