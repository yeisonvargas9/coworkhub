package com.coworkhub.coworkhub.repository;

import com.coworkhub.coworkhub.entity.Member;
import com.coworkhub.coworkhub.enums.MemberStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    /** Los listados traen plan y cuenta en la misma consulta (evita el problema N+1). */
    @Override
    @EntityGraph(attributePaths = {"membershipPlan", "userAccount"})
    List<Member> findAll();

    @EntityGraph(attributePaths = {"membershipPlan", "userAccount"})
    List<Member> findByStatus(MemberStatus status);

    @EntityGraph(attributePaths = {"membershipPlan", "userAccount"})
    List<Member> findByFullNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = {"membershipPlan", "userAccount"})
    List<Member> findByFullNameContainingIgnoreCaseAndStatus(String name, MemberStatus status);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByMembershipPlanId(Long planId);
}
