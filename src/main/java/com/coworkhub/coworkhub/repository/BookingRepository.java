package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Booking;
import com.coworkhub.coworkhub.enums.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Las consultas de lectura traen sala, miembro y servicios en la misma consulta (sin N+1).

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    Optional<Booking> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findAllByOrderByStartTimeDesc();

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByMemberIdOrderByStartTimeDesc(Long memberId);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByRoomIdOrderByStartTimeDesc(Long roomId);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByRoomIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
            Long roomId, LocalDateTime from, LocalDateTime to);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByStatusOrderByStartTimeDesc(BookingStatus status);

    /** Reservas de un miembro que empiezan dentro de un rango (sirve para sumar las horas del mes). */
    List<Booking> findByMemberIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(
            Long memberId, LocalDateTime from, LocalDateTime to);

    /** Cuantas reservas activas futuras tiene un miembro (RN-06). */
    long countByMemberIdAndStatusInAndStartTimeAfter(Long memberId, Collection<BookingStatus> statuses,
                                                     LocalDateTime time);

    /** Hay otra reserva activa de esa sala que se cruce con [start, end)? (RN-01). Si una termina justo cuando empieza la otra, no se cruzan. */
    @Query("select count(b) > 0 from Booking b where b.room.id = :roomId and b.status in :statuses "
            + "and b.startTime < :end and b.endTime > :start")
    boolean existsOverlap(@Param("roomId") Long roomId, @Param("statuses") Collection<BookingStatus> statuses,
                          @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** Ids de las salas de una sede que estan ocupadas en el rango (para la disponibilidad, RF-03). */
    @Query("select distinct b.room.id from Booking b where b.room.location.id = :locationId "
            + "and b.status in :statuses and b.startTime < :end and b.endTime > :start")
    List<Long> findBusyRoomIds(@Param("locationId") Long locationId, @Param("statuses") Collection<BookingStatus> statuses,
                               @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    boolean existsByRoomId(Long roomId);

    boolean existsByMemberId(Long memberId);
}
