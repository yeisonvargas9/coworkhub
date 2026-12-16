package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.BookingCreateRequest;
import com.coworkhub.coworkhub.dto.BookingResponse;
import com.coworkhub.coworkhub.dto.BookingServiceRequest;
import com.coworkhub.coworkhub.enums.BookingStatus;
import com.coworkhub.coworkhub.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints de reservas (RF-04 a RF-09).
 * Acceso: ADMIN y RECEPTIONIST; un MEMBER solo sobre sus propias reservas (se aplica en el Bloque 4).
 * Confirmar y completar son solo para ADMIN y RECEPTIONIST.
 */
@RestController
@RequestMapping("/api/reservas")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingCreateRequest request) {
        return bookingService.create(request);
    }

    @GetMapping("/{id}")
    public BookingResponse findById(@PathVariable Long id) {
        return bookingService.findById(id);
    }

    /** Lista con un filtro: ?miembroId=  |  ?salaId=&fecha=2030-06-03  |  ?estado=PENDING */
    @GetMapping
    public List<BookingResponse> search(@RequestParam(required = false) Long miembroId,
                                        @RequestParam(required = false) Long salaId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam(required = false) BookingStatus estado) {
        return bookingService.search(miembroId, salaId, fecha, estado);
    }

    @PostMapping("/{id}/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse addService(@PathVariable Long id, @Valid @RequestBody BookingServiceRequest request) {
        return bookingService.addService(id, request);
    }

    @DeleteMapping("/{id}/servicios/{servicioId}")
    public void removeService(@PathVariable Long id, @PathVariable Long servicioId) {
        bookingService.removeService(id, servicioId);
    }

    @PostMapping("/{id}/confirmar")
    public BookingResponse confirm(@PathVariable Long id) {
        return bookingService.confirm(id);
    }

    @PostMapping("/{id}/cancelar")
    public BookingResponse cancel(@PathVariable Long id) {
        return bookingService.cancel(id);
    }

    @PostMapping("/{id}/completar")
    public BookingResponse complete(@PathVariable Long id) {
        return bookingService.complete(id);
    }
}
