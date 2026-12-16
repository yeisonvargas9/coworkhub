package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.service.RoomService;
import com.coworkhub.coworkhub.dto.RoomRequest;
import com.coworkhub.coworkhub.dto.RoomResponse;
import com.coworkhub.coworkhub.entity.Equipment;
import com.coworkhub.coworkhub.entity.Location;
import com.coworkhub.coworkhub.entity.Room;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.BookingRepository;
import com.coworkhub.coworkhub.repository.EquipmentRepository;
import com.coworkhub.coworkhub.repository.LocationRepository;
import com.coworkhub.coworkhub.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Logica de negocio de las salas y su equipamiento (RF-01). */
@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final BookingRepository bookingRepository;

    public RoomServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
                       EquipmentRepository equipmentRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.bookingRepository = bookingRepository;
    }

    /** Lista todas las salas, o solo las de una sede si se envia locationId. */
    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> findAll(Long locationId) {
        List<Room> rooms = locationId == null ? roomRepository.findAll() : roomRepository.findByLocationId(locationId);
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse findById(Long id) {
        return RoomResponse.from(getOrThrow(id));
    }

    /** RN-11: el nombre de la sala es unico dentro de su sede. */
    @Override
    @Transactional
    public RoomResponse create(RoomRequest request) {
        String name = request.name().trim();
        if (roomRepository.existsByLocationIdAndNameIgnoreCase(request.locationId(), name)) {
            throw new BusinessException("RN-11", "Ya existe una sala con ese nombre en la sede");
        }
        Room room = new Room();
        apply(room, name, request);
        return RoomResponse.from(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = getOrThrow(id);
        String name = request.name().trim();
        if (roomRepository.existsByLocationIdAndNameIgnoreCaseAndIdNot(request.locationId(), name, id)) {
            throw new BusinessException("RN-11", "Ya existe una sala con ese nombre en la sede");
        }
        apply(room, name, request);
        return RoomResponse.from(roomRepository.save(room));
    }

    /** RN-12: no se elimina una sala que tenga reservas. */
    @Override
    @Transactional
    public void delete(Long id) {
        Room room = getOrThrow(id);
        if (bookingRepository.existsByRoomId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar la sala porque tiene reservas");
        }
        roomRepository.delete(room);
    }

    private void apply(Room room, String name, RoomRequest r) {
        Location location = locationRepository.findById(r.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("La sede " + r.locationId() + " no existe"));
        Set<Equipment> equipment = new HashSet<>();
        if (r.equipmentIds() != null) {
            for (Long equipmentId : r.equipmentIds()) {
                equipment.add(equipmentRepository.findById(equipmentId)
                        .orElseThrow(() -> new ResourceNotFoundException("El equipamiento " + equipmentId + " no existe")));
            }
        }
        room.setName(name);
        room.setType(r.type());
        room.setCapacity(r.capacity());
        room.setHourlyRate(r.hourlyRate());
        room.setActive(r.active() == null ? Boolean.TRUE : r.active());
        room.setLocation(location);
        room.setEquipment(equipment);
    }

    private Room getOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La sala " + id + " no existe"));
    }
}
