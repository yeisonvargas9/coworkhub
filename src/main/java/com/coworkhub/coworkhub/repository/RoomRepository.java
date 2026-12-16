package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Trae sede y equipamiento en la misma consulta (evita el problema N+1). */
    @Override
    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findAll();

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocationId(Long locationId);

    boolean existsByLocationId(Long locationId);

    boolean existsByLocationIdAndNameIgnoreCase(Long locationId, String name);

    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);

    /** Indica si algun cuarto usa ese equipamiento (para no borrarlo si esta en uso, RN-12). */
    @Query("select count(r) > 0 from Room r join r.equipment e where e.id = :equipmentId")
    boolean existsByEquipmentId(@Param("equipmentId") Long equipmentId);

    /**
     * Busca la sala BLOQUEANDO su fila (SELECT ... FOR UPDATE).
     * Asi dos solicitudes simultaneas para la misma sala se turnan y no pueden crear
     * reservas que se crucen (RN-01).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}
