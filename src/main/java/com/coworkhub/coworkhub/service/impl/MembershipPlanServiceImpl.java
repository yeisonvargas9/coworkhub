package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.service.MembershipPlanService;
import com.coworkhub.coworkhub.dto.MembershipPlanRequest;
import com.coworkhub.coworkhub.dto.MembershipPlanResponse;
import com.coworkhub.coworkhub.entity.MembershipPlan;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.MemberRepository;
import com.coworkhub.coworkhub.repository.MembershipPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio de los planes de membresia (RF-01). */
@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository, MemberRepository memberRepository) {
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> findAll() {
        return planRepository.findAll().stream().map(MembershipPlanResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanResponse findById(Long id) {
        return MembershipPlanResponse.from(getOrThrow(id));
    }

    /** RN-11: el nombre del plan es unico. */
    @Override
    @Transactional
    public MembershipPlanResponse create(MembershipPlanRequest request) {
        String name = request.name().trim();
        if (planRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("RN-11", "Ya existe un plan con ese nombre");
        }
        MembershipPlan plan = new MembershipPlan();
        apply(plan, name, request);
        return MembershipPlanResponse.from(planRepository.save(plan));
    }

    @Override
    @Transactional
    public MembershipPlanResponse update(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = getOrThrow(id);
        String name = request.name().trim();
        if (planRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException("RN-11", "Ya existe un plan con ese nombre");
        }
        apply(plan, name, request);
        return MembershipPlanResponse.from(planRepository.save(plan));
    }

    /** RN-12: no se elimina un plan que tenga miembros. */
    @Override
    @Transactional
    public void delete(Long id) {
        MembershipPlan plan = getOrThrow(id);
        if (memberRepository.existsByMembershipPlanId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar el plan porque tiene miembros");
        }
        planRepository.delete(plan);
    }

    private void apply(MembershipPlan plan, String name, MembershipPlanRequest r) {
        plan.setName(name);
        plan.setIncludedHoursPerMonth(r.includedHoursPerMonth());
        plan.setOverageDiscount(r.overageDiscount());
        plan.setMaxActiveBookings(r.maxActiveBookings());
    }

    private MembershipPlan getOrThrow(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El plan " + id + " no existe"));
    }
}
