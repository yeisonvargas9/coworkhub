package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.entity.Member;
import com.coworkhub.coworkhub.enums.MemberStatus;

/** username es null si el miembro no tiene cuenta. Nunca se devuelve la contrasena. */
public record MemberResponse(Long id, String documentNumber, String fullName, String email,
                             MemberStatus status, Long planId, String planName, String username) {

    public static MemberResponse from(Member m) {
        String username = m.getUserAccount() == null ? null : m.getUserAccount().getUsername();
        return new MemberResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(),
                m.getStatus(), m.getMembershipPlan().getId(), m.getMembershipPlan().getName(), username);
    }
}
