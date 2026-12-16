package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.RoomRequest;
import com.coworkhub.coworkhub.dto.RoomResponse;
import java.util.List;

/** Contrato de la logica de negocio de Room. La implementacion esta en service.impl. */
public interface RoomService {

    /** Lista todas las salas, o solo las de una sede si se envia locationId. */
    List<RoomResponse> findAll(Long locationId);

    RoomResponse findById(Long id);

    /** RN-11: el nombre de la sala es unico dentro de su sede. */
    RoomResponse create(RoomRequest request);

    RoomResponse update(Long id, RoomRequest request);

    /** RN-12: no se elimina una sala que tenga reservas. */
    void delete(Long id);
}
