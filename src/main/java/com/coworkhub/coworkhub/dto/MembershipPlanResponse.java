package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.MembershipPlan;

public record MembershipPlanResponse(Long id, String name, Integer includedHoursPerMonth,
                                     Integer overageDiscount, Integer maxActiveBookings) {

    public static MembershipPlanResponse from(MembershipPlan p) {
        return new MembershipPlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(),
                p.getOverageDiscount(), p.getMaxActiveBookings());
    }
}
