package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByLocationId(Long locationId);

    boolean existsByLocationId(Long locationId);

    boolean existsByLocationIdAndNameIgnoreCase(Long locationId, String name);

    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);

    /** Indica si algun cuarto usa ese equipamiento (para no borrarlo si esta en uso, RN-12). */
    @Query("select count(r) > 0 from Room r join r.equipment e where e.id = :equipmentId")
    boolean existsByEquipmentId(@Param("equipmentId") Long equipmentId);
}
