package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.BookingCreateRequest;
import com.coworkhub.coworkhub.dto.BookingResponse;
import com.coworkhub.coworkhub.dto.BookingServiceRequest;
import com.coworkhub.coworkhub.enums.BookingStatus;

import java.time.LocalDate;
import java.util.List;

/** Contrato de la logica de negocio de las reservas (RF-04 a RF-09). */
public interface BookingService {

    /** Crea una reserva aplicando RN-01 a RN-07 y devuelve el costo calculado. */
    BookingResponse create(BookingCreateRequest request);

    BookingResponse findById(Long id);

    /** Lista con un filtro: por miembro, por sala (y fecha) o por estado. */
    List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status);

    /** Agrega un servicio a una reserva PENDING y recalcula el costo (RN-10). */
    BookingResponse addService(Long bookingId, BookingServiceRequest request);

    /** Quita un servicio de una reserva PENDING y recalcula el costo (RN-10). */
    void removeService(Long bookingId, Long serviceId);

    /** PENDING -> CONFIRMED (RN-09). */
    BookingResponse confirm(Long id);

    /** Cancela aplicando RN-08 y devuelve el cargo. */
    BookingResponse cancel(Long id);

    /** CONFIRMED -> COMPLETED (RN-09). */
    BookingResponse complete(Long id);

    /** Id del miembro dueno de la reserva (lo usa la seguridad para verificar el duenio). */
    Long findOwnerMemberId(Long bookingId);
}
