package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.dto.RoomResponse;
import com.coworkhub.coworkhub.entity.Equipment;
import com.coworkhub.coworkhub.entity.Room;
import com.coworkhub.coworkhub.enums.BookingStatus;
import com.coworkhub.coworkhub.exception.BadRequestException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.BookingRepository;
import com.coworkhub.coworkhub.repository.LocationRepository;
import com.coworkhub.coworkhub.repository.RoomRepository;
import com.coworkhub.coworkhub.service.AvailabilityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private static final List<BookingStatus> ACTIVE = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final BookingRepository bookingRepository;

    public AvailabilityServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
                                   BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> findAvailable(Long locationId, LocalDate date, LocalTime from, LocalTime to,
                                            Integer minCapacity, List<Long> equipmentIds) {
        if (!from.isBefore(to)) {
            throw new BadRequestException("La hora de inicio debe ser anterior a la hora de fin");
        }
        if (!locationRepository.existsById(locationId)) {
            throw new ResourceNotFoundException("La sede " + locationId + " no existe");
        }
        LocalDateTime start = date.atTime(from);
        LocalDateTime end = date.atTime(to);
        Set<Long> busyRoomIds = new HashSet<>(bookingRepository.findBusyRoomIds(locationId, ACTIVE, start, end));

        return roomRepository.findByLocationId(locationId).stream()
                .filter(room -> Boolean.TRUE.equals(room.getActive()))
                .filter(room -> !busyRoomIds.contains(room.getId()))
                .filter(room -> minCapacity == null || room.getCapacity() >= minCapacity)
                .filter(room -> hasAllEquipment(room, equipmentIds))
                .map(RoomResponse::from)
                .toList();
    }

    private boolean hasAllEquipment(Room room, List<Long> equipmentIds) {
        if (equipmentIds == null || equipmentIds.isEmpty()) {
            return true;
        }
        Set<Long> roomEquipmentIds = room.getEquipment().stream().map(Equipment::getId).collect(Collectors.toSet());
        return roomEquipmentIds.containsAll(equipmentIds);
    }
}
