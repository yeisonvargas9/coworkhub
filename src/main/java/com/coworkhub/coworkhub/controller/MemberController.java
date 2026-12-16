package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.ConsumptionResponse;
import com.coworkhub.coworkhub.dto.MemberCreateRequest;
import com.coworkhub.coworkhub.dto.MemberResponse;
import com.coworkhub.coworkhub.dto.MemberUpdateRequest;
import com.coworkhub.coworkhub.enums.MemberStatus;
import com.coworkhub.coworkhub.service.ConsumptionService;
import com.coworkhub.coworkhub.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de miembros (RF-02 y RF-10).
 * Acceso: ADMIN y RECEPTIONIST; un MEMBER solo puede consultar el suyo (se aplica en el Bloque 4).
 */
@RestController
@RequestMapping("/api/miembros")
public class MemberController {

    private final MemberService memberService;
    private final ConsumptionService consumptionService;

    public MemberController(MemberService memberService, ConsumptionService consumptionService) {
        this.memberService = memberService;
        this.consumptionService = consumptionService;
    }

    /** Lista con filtros opcionales: ?nombre=ana&estado=SUSPENDED */
    @GetMapping
    public List<MemberResponse> search(@RequestParam(required = false) String nombre,
                                       @RequestParam(required = false) MemberStatus estado) {
        return memberService.search(nombre, estado);
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable Long id) {
        return memberService.findById(id);
    }

    /** Consumo del mes (RF-10): ?mes=2030-06. Si no se envia mes, se usa el mes actual. */
    @GetMapping("/{id}/consumo")
    public ConsumptionResponse consumption(@PathVariable Long id, @RequestParam(required = false) String mes) {
        return consumptionService.getConsumption(id, mes);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(@Valid @RequestBody MemberCreateRequest request) {
        return memberService.create(request);
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberUpdateRequest request) {
        return memberService.update(id, request);
    }

    @PatchMapping("/{id}/suspender")
    public MemberResponse suspend(@PathVariable Long id) {
        return memberService.suspend(id);
    }

    @PatchMapping("/{id}/activar")
    public MemberResponse activate(@PathVariable Long id) {
        return memberService.activate(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}
