package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.service.MemberService;
import com.coworkhub.coworkhub.dto.MemberCreateRequest;
import com.coworkhub.coworkhub.dto.MemberResponse;
import com.coworkhub.coworkhub.dto.MemberUpdateRequest;
import com.coworkhub.coworkhub.entity.Member;
import com.coworkhub.coworkhub.entity.MembershipPlan;
import com.coworkhub.coworkhub.entity.UserAccount;
import com.coworkhub.coworkhub.enums.MemberStatus;
import com.coworkhub.coworkhub.enums.Role;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.BookingRepository;
import com.coworkhub.coworkhub.repository.MemberRepository;
import com.coworkhub.coworkhub.repository.MembershipPlanRepository;
import com.coworkhub.coworkhub.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Logica de negocio de los miembros (RF-02). */
@Service
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final UserAccountRepository userAccountRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberServiceImpl(MemberRepository memberRepository, MembershipPlanRepository planRepository,
                         UserAccountRepository userAccountRepository, BookingRepository bookingRepository,
                         PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.userAccountRepository = userAccountRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Lista miembros con filtros opcionales por nombre (contiene) y por estado. */
    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> search(String name, MemberStatus status) {
        boolean hasName = name != null && !name.isBlank();
        List<Member> members;
        if (hasName && status != null) {
            members = memberRepository.findByFullNameContainingIgnoreCaseAndStatus(name.trim(), status);
        } else if (hasName) {
            members = memberRepository.findByFullNameContainingIgnoreCase(name.trim());
        } else if (status != null) {
            members = memberRepository.findByStatus(status);
        } else {
            members = memberRepository.findAll();
        }
        return members.stream().map(MemberResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponse findById(Long id) {
        return MemberResponse.from(getOrThrow(id));
    }

    /** Registra el miembro y su cuenta (rol MEMBER) a la vez. RN-11: documento, email y usuario unicos. */
    @Override
    @Transactional
    public MemberResponse create(MemberCreateRequest r) {
        String document = r.documentNumber().trim();
        String email = r.email().trim();
        String username = r.username().trim();
        if (memberRepository.existsByDocumentNumber(document)) {
            throw new BusinessException("RN-11", "Ya existe un miembro con ese documento");
        }
        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("RN-11", "Ya existe un miembro con ese email");
        }
        if (userAccountRepository.existsByUsername(username)) {
            throw new BusinessException("RN-11", "Ya existe un usuario con ese nombre de usuario");
        }
        MembershipPlan plan = getPlanOrThrow(r.planId());

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(r.password()));
        account.setRole(Role.MEMBER);

        Member member = new Member();
        member.setDocumentNumber(document);
        member.setFullName(r.fullName().trim());
        member.setEmail(email);
        member.setStatus(MemberStatus.ACTIVE);
        member.setMembershipPlan(plan);
        member.setUserAccount(account); // se guarda junto con el miembro (cascade)
        return MemberResponse.from(memberRepository.save(member));
    }

    @Override
    @Transactional
    public MemberResponse update(Long id, MemberUpdateRequest r) {
        Member member = getOrThrow(id);
        String email = r.email().trim();
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessException("RN-11", "Ya existe un miembro con ese email");
        }
        member.setFullName(r.fullName().trim());
        member.setEmail(email);
        member.setMembershipPlan(getPlanOrThrow(r.planId()));
        return MemberResponse.from(memberRepository.save(member));
    }

    /** Un miembro suspendido sigue existiendo pero no puede reservar (RN-05). */
    @Override
    @Transactional
    public MemberResponse suspend(Long id) {
        Member member = getOrThrow(id);
        member.setStatus(MemberStatus.SUSPENDED);
        return MemberResponse.from(memberRepository.save(member));
    }

    @Override
    @Transactional
    public MemberResponse activate(Long id) {
        Member member = getOrThrow(id);
        member.setStatus(MemberStatus.ACTIVE);
        return MemberResponse.from(memberRepository.save(member));
    }

    /** RN-12: no se elimina un miembro con reservas. Si no tiene, se borra tambien su cuenta. */
    @Override
    @Transactional
    public void delete(Long id) {
        Member member = getOrThrow(id);
        if (bookingRepository.existsByMemberId(id)) {
            throw new BusinessException("RN-12", "No se puede eliminar el miembro porque tiene reservas");
        }
        memberRepository.delete(member);
    }

    private Member getOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El miembro " + id + " no existe"));
    }

    private MembershipPlan getPlanOrThrow(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("El plan " + planId + " no existe"));
    }
}
