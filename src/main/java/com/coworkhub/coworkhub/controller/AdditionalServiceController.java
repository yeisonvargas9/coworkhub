package com.coworkhub.coworkhub.controller;

import com.coworkhub.coworkhub.dto.AdditionalServiceRequest;
import com.coworkhub.coworkhub.dto.AdditionalServiceResponse;
import com.coworkhub.coworkhub.service.AdditionalServiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints de servicios adicionales (RF-01). Acceso: GET autenticado; POST, PUT y DELETE solo ADMIN (se aplica en el Bloque 4). */
@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController {

    private final AdditionalServiceService additionalServiceService;

    public AdditionalServiceController(AdditionalServiceService additionalServiceService) {
        this.additionalServiceService = additionalServiceService;
    }

    @GetMapping
    public List<AdditionalServiceResponse> findAll() {
        return additionalServiceService.findAll();
    }

    @GetMapping("/{id}")
    public AdditionalServiceResponse findById(@PathVariable Long id) {
        return additionalServiceService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdditionalServiceResponse create(@Valid @RequestBody AdditionalServiceRequest request) {
        return additionalServiceService.create(request);
    }

    @PutMapping("/{id}")
    public AdditionalServiceResponse update(@PathVariable Long id, @Valid @RequestBody AdditionalServiceRequest request) {
        return additionalServiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        additionalServiceService.delete(id);
    }
}
