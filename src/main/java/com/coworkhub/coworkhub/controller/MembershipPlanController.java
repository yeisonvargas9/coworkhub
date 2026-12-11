package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.MembershipPlanRequest;
import com.coworkhub.coworkhub.dto.MembershipPlanResponse;
import com.coworkhub.coworkhub.service.MembershipPlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints de planes de membresia (RF-01). Acceso: GET autenticado; POST, PUT y DELETE solo ADMIN (se aplica en el Bloque 4). */
@RestController
@RequestMapping("/api/planes")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public MembershipPlanController(MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }

    @GetMapping
    public List<MembershipPlanResponse> findAll() {
        return membershipPlanService.findAll();
    }

    @GetMapping("/{id}")
    public MembershipPlanResponse findById(@PathVariable Long id) {
        return membershipPlanService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipPlanResponse create(@Valid @RequestBody MembershipPlanRequest request) {
        return membershipPlanService.create(request);
    }

    @PutMapping("/{id}")
    public MembershipPlanResponse update(@PathVariable Long id, @Valid @RequestBody MembershipPlanRequest request) {
        return membershipPlanService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        membershipPlanService.delete(id);
    }
}
