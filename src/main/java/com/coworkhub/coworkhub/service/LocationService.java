package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.LocationRequest;
import com.coworkhub.coworkhub.dto.LocationResponse;
import com.coworkhub.coworkhub.entity.Location;
import com.coworkhub.coworkhub.exception.BadRequestException;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.LocationRepository;
import com.coworkhub.coworkhub.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio de las sedes (RF-01). */
@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;

    public LocationService(LocationRepository locationRepository, RoomRepository roomRepository) {
        this.locationRepository = locationRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findAll() {
        return locationRepository.findAll().stream().map(LocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse findById(Long id) {
        return LocationResponse.from(getOrThrow(id));
    }

    @Transactional
    public LocationResponse create(LocationRequest request) {
        Location location = new Location();
        apply(location, request);
        return LocationResponse.from(locationRepository.save(location));
    }

    @Transactional
    public LocationResponse update(Long id, LocationRequest request) {
        Location location = getOrThrow(id);
        apply(location, request);
        return LocationResponse.from(locationRepository.save(location));
    }

    /** RN-12: no se elimina una sede que tenga salas. */
    @Transactional
    public void delete(Long id) {
        Location location = getOrThrow(id);
        if (roomRepository.existsByLocationId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar la sede porque tiene salas");
        }
        locationRepository.delete(location);
    }

    private void apply(Location location, LocationRequest r) {
        if (!r.openingTime().isBefore(r.closingTime())) {
            throw new BadRequestException("La hora de apertura debe ser anterior a la hora de cierre");
        }
        location.setName(r.name().trim());
        location.setCity(r.city().trim());
        location.setAddress(r.address().trim());
        location.setOpeningTime(r.openingTime());
        location.setClosingTime(r.closingTime());
    }

    private Location getOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La sede " + id + " no existe"));
    }
}
