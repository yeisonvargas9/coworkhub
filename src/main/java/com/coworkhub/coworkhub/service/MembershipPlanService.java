package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.MembershipPlanRequest;
import com.coworkhub.coworkhub.dto.MembershipPlanResponse;
import java.util.List;

/** Contrato de la logica de negocio de MembershipPlan. La implementacion esta en service.impl. */
public interface MembershipPlanService {

/** Logica de negocio de los planes de membresia (RF-01). */
    List<MembershipPlanResponse> findAll();

    MembershipPlanResponse findById(Long id);

    /** RN-11: el nombre del plan es unico. */
    MembershipPlanResponse create(MembershipPlanRequest request);

    MembershipPlanResponse update(Long id, MembershipPlanRequest request);

    /** RN-12: no se elimina un plan que tenga miembros. */
    void delete(Long id);
}
