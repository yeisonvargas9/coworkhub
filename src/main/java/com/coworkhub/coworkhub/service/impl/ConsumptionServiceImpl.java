package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.dto.ConsumptionResponse;
import com.coworkhub.coworkhub.entity.Member;
import com.coworkhub.coworkhub.exception.BadRequestException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.BookingRepository;
import com.coworkhub.coworkhub.repository.MemberRepository;
import com.coworkhub.coworkhub.service.BookingCostCalculator;
import com.coworkhub.coworkhub.service.ConsumptionService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Service
public class ConsumptionServiceImpl implements ConsumptionService {

    private final MemberRepository memberRepository;
    private final BookingRepository bookingRepository;
    private final BookingCostCalculator costCalculator;
    private final Clock clock;

    public ConsumptionServiceImpl(MemberRepository memberRepository, BookingRepository bookingRepository,
                                  BookingCostCalculator costCalculator, @Qualifier("systemClock") Clock clock) {
        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
        this.costCalculator = costCalculator;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ConsumptionResponse getConsumption(Long memberId, String month) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("El miembro " + memberId + " no existe"));
        YearMonth yearMonth = parseMonth(month);
        BigDecimal used = usedHours(memberId, yearMonth);
        BigDecimal included = BigDecimal.valueOf(member.getMembershipPlan().getIncludedHoursPerMonth());
        return new ConsumptionResponse(memberId, member.getMembershipPlan().getName(), yearMonth.toString(),
                member.getMembershipPlan().getIncludedHoursPerMonth(), used,
                included.subtract(used).max(BigDecimal.ZERO),
                used.subtract(included).max(BigDecimal.ZERO));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal usedHours(Long memberId, YearMonth month) {
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay();
        return costCalculator.consumedHours(
                bookingRepository.findByMemberIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(memberId, from, to));
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now(clock);
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException e) {
            throw new BadRequestException("El mes debe tener el formato yyyy-MM (por ejemplo 2030-06)");
        }
    }
}
