package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.entity.Booking;
import com.coworkhub.coworkhub.entity.BookingItem;
import com.coworkhub.coworkhub.entity.MembershipPlan;
import com.coworkhub.coworkhub.entity.Room;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;

/** Calculos de horas y costos de una reserva (RN-07). No toca la base de datos. */
@Component
public class BookingCostCalculator {

    private static final BigDecimal SIXTY = BigDecimal.valueOf(60);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    /** Horas entre dos momentos, con 2 decimales (45 min = 0.75). */
    public BigDecimal hoursBetween(LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        return BigDecimal.valueOf(minutes).divide(SIXTY, 2, RoundingMode.HALF_UP);
    }

    /**
     * Una reserva consume horas del plan si esta PENDING, CONFIRMED o COMPLETED.
     * Una cancelada devuelve las horas (RN-08), salvo que haya tenido cargo (cancelacion tardia).
     */
    public boolean consumesHours(Booking booking) {
        return switch (booking.getStatus()) {
            case PENDING, CONFIRMED, COMPLETED -> true;
            case CANCELLED -> booking.getCancellationFee().signum() > 0;
        };
    }

    /** Suma las horas que consumen las reservas dadas. */
    public BigDecimal consumedHours(Collection<Booking> bookings) {
        return bookings.stream()
                .filter(this::consumesHours)
                .map(b -> hoursBetween(b.getStartTime(), b.getEndTime()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Costo de la sala (RN-07): las horas que el plan aun incluye en el mes no se cobran;
     * las excedentes valen hourlyRate x (1 - overageDiscount).
     *
     * @param bookingHours horas de esta reserva
     * @param usedHours    horas que el miembro ya consumio en ese mes
     */
    public BigDecimal roomCost(Room room, MembershipPlan plan, BigDecimal bookingHours, BigDecimal usedHours) {
        BigDecimal included = BigDecimal.valueOf(plan.getIncludedHoursPerMonth());
        BigDecimal hoursLeft = included.subtract(usedHours).max(BigDecimal.ZERO);
        BigDecimal coveredByPlan = bookingHours.min(hoursLeft);
        BigDecimal excessHours = bookingHours.subtract(coveredByPlan);
        BigDecimal discountFactor = HUNDRED.subtract(BigDecimal.valueOf(plan.getOverageDiscount()))
                .divide(HUNDRED, 4, RoundingMode.HALF_UP);
        BigDecimal excessRate = room.getHourlyRate().multiply(discountFactor);
        return excessHours.multiply(excessRate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Suma quantity x appliedUnitPrice de los servicios de la reserva. */
    public BigDecimal servicesCost(Collection<BookingItem> items) {
        return items.stream()
                .map(i -> i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
