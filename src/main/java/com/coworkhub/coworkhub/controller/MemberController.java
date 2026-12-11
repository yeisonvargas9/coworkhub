package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.MemberCreateRequest;
import com.coworkhub.coworkhub.dto.MemberResponse;
import com.coworkhub.coworkhub.dto.MemberUpdateRequest;
import com.coworkhub.coworkhub.enums.MemberStatus;
import com.coworkhub.coworkhub.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de miembros (RF-02).
 * Acceso: ADMIN y RECEPTIONIST; un MEMBER solo puede consultar el suyo (se aplica en el Bloque 4).
 */
@RestController
@RequestMapping("/api/miembros")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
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
