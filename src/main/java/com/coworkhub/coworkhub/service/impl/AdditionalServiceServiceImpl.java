package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.service.AdditionalServiceService;
import com.coworkhub.coworkhub.dto.AdditionalServiceRequest;
import com.coworkhub.coworkhub.dto.AdditionalServiceResponse;
import com.coworkhub.coworkhub.entity.AdditionalService;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.AdditionalServiceRepository;
import com.coworkhub.coworkhub.repository.BookingItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio de los servicios adicionales (RF-01). */
@Service
public class AdditionalServiceServiceImpl implements AdditionalServiceService {

    private final AdditionalServiceRepository serviceRepository;
    private final BookingItemRepository bookingItemRepository;

    public AdditionalServiceServiceImpl(AdditionalServiceRepository serviceRepository,
                                    BookingItemRepository bookingItemRepository) {
        this.serviceRepository = serviceRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdditionalServiceResponse> findAll() {
        return serviceRepository.findAll().stream().map(AdditionalServiceResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdditionalServiceResponse findById(Long id) {
        return AdditionalServiceResponse.from(getOrThrow(id));
    }

    /** RN-11: el nombre del servicio es unico. */
    @Override
    @Transactional
    public AdditionalServiceResponse create(AdditionalServiceRequest request) {
        String name = request.name().trim();
        if (serviceRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("RN-11", "Ya existe un servicio adicional con ese nombre");
        }
        AdditionalService service = new AdditionalService();
        service.setName(name);
        service.setUnitPrice(request.unitPrice());
        return AdditionalServiceResponse.from(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public AdditionalServiceResponse update(Long id, AdditionalServiceRequest request) {
        AdditionalService service = getOrThrow(id);
        String name = request.name().trim();
        if (serviceRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException("RN-11", "Ya existe un servicio adicional con ese nombre");
        }
        service.setName(name);
        service.setUnitPrice(request.unitPrice());
        return AdditionalServiceResponse.from(serviceRepository.save(service));
    }

    /** RN-12: no se elimina un servicio que ya se uso en alguna reserva. */
    @Override
    @Transactional
    public void delete(Long id) {
        AdditionalService service = getOrThrow(id);
        if (bookingItemRepository.existsByAdditionalServiceId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar el servicio porque se usa en alguna reserva");
        }
        serviceRepository.delete(service);
    }

    private AdditionalService getOrThrow(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El servicio adicional " + id + " no existe"));
    }
}
