package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.AdditionalServiceRequest;
import com.coworkhub.coworkhub.dto.AdditionalServiceResponse;
import java.util.List;

/** Contrato de la logica de negocio de AdditionalService. La implementacion esta en service.impl. */
public interface AdditionalServiceService {

/** Logica de negocio de los servicios adicionales (RF-01). */
    List<AdditionalServiceResponse> findAll();

    AdditionalServiceResponse findById(Long id);

    /** RN-11: el nombre del servicio es unico. */
    AdditionalServiceResponse create(AdditionalServiceRequest request);

    AdditionalServiceResponse update(Long id, AdditionalServiceRequest request);

    /** RN-12: no se elimina un servicio que ya se uso en alguna reserva. */
    void delete(Long id);
}
