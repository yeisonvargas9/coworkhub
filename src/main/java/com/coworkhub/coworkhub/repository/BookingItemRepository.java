package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {

    boolean existsByAdditionalServiceId(Long additionalServiceId);
}
