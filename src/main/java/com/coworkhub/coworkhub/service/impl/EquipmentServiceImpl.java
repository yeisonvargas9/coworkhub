package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.service.EquipmentService;
import com.coworkhub.coworkhub.dto.EquipmentRequest;
import com.coworkhub.coworkhub.dto.EquipmentResponse;
import com.coworkhub.coworkhub.entity.Equipment;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.EquipmentRepository;
import com.coworkhub.coworkhub.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio del equipamiento (RF-01). */
@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RoomRepository roomRepository;

    public EquipmentServiceImpl(EquipmentRepository equipmentRepository, RoomRepository roomRepository) {
        this.equipmentRepository = equipmentRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentResponse> findAll() {
        return equipmentRepository.findAll().stream().map(EquipmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipmentResponse findById(Long id) {
        return EquipmentResponse.from(getOrThrow(id));
    }

    /** RN-11: el nombre del equipamiento es unico. */
    @Override
    @Transactional
    public EquipmentResponse create(EquipmentRequest request) {
        String name = request.name().trim();
        if (equipmentRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("RN-11", "Ya existe un equipamiento con ese nombre");
        }
        Equipment equipment = new Equipment();
        equipment.setName(name);
        return EquipmentResponse.from(equipmentRepository.save(equipment));
    }

    @Override
    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest request) {
        Equipment equipment = getOrThrow(id);
        String name = request.name().trim();
        if (equipmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException("RN-11", "Ya existe un equipamiento con ese nombre");
        }
        equipment.setName(name);
        return EquipmentResponse.from(equipmentRepository.save(equipment));
    }

    /** RN-12: no se elimina un equipamiento que alguna sala este usando. */
    @Override
    @Transactional
    public void delete(Long id) {
        Equipment equipment = getOrThrow(id);
        if (roomRepository.existsByEquipmentId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar el equipamiento porque lo usa alguna sala");
        }
        equipmentRepository.delete(equipment);
    }

    private Equipment getOrThrow(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El equipamiento " + id + " no existe"));
    }
}
