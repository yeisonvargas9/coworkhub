package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.coworkhub.coworkhub.enums.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByMembershipPlanId(Long planId);

    List<Member> findByStatus(MemberStatus status);

    List<Member> findByFullNameContainingIgnoreCase(String name);

    List<Member> findByFullNameContainingIgnoreCaseAndStatus(String name, MemberStatus status);
}
