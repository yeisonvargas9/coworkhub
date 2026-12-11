package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByRoomId(Long roomId);

    boolean existsByMemberId(Long memberId);
}
