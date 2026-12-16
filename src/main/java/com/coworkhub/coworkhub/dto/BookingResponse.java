package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.Booking;
import com.coworkhub.coworkhub.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record BookingResponse(Long id, Long roomId, String roomName, Long memberId, String memberName,
                              LocalDateTime startTime, LocalDateTime endTime, Integer attendees,
                              BookingStatus status, BigDecimal roomCost, BigDecimal servicesCost,
                              BigDecimal totalCost, BigDecimal cancellationFee,
                              List<BookingItemResponse> services) {

    public static BookingResponse from(Booking b) {
        List<BookingItemResponse> services = b.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getAdditionalService().getId()))
                .map(BookingItemResponse::from)
                .toList();
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getRoom().getName(),
                b.getMember().getId(), b.getMember().getFullName(), b.getStartTime(), b.getEndTime(),
                b.getAttendees(), b.getStatus(), b.getRoomCost(), b.getServicesCost(), b.getTotalCost(),
                b.getCancellationFee(), services);
    }
}
