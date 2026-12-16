package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.LocationRequest;
import com.coworkhub.coworkhub.dto.LocationResponse;
import java.util.List;

/** Contrato de la logica de negocio de Location. La implementacion esta en service.impl. */
public interface LocationService {

/** Logica de negocio de las sedes (RF-01). */
    List<LocationResponse> findAll();

    LocationResponse findById(Long id);

    LocationResponse create(LocationRequest request);

    LocationResponse update(Long id, LocationRequest request);

    /** RN-12: no se elimina una sede que tenga salas. */
    void delete(Long id);
}
