package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.EquipmentRequest;
import com.coworkhub.coworkhub.dto.EquipmentResponse;
import java.util.List;

/** Contrato de la logica de negocio de Equipment. La implementacion esta en service.impl. */
public interface EquipmentService {

/** Logica de negocio del equipamiento (RF-01). */
    List<EquipmentResponse> findAll();

    EquipmentResponse findById(Long id);

    /** RN-11: el nombre del equipamiento es unico. */
    EquipmentResponse create(EquipmentRequest request);

    EquipmentResponse update(Long id, EquipmentRequest request);

    /** RN-12: no se elimina un equipamiento que alguna sala este usando. */
    void delete(Long id);
}
