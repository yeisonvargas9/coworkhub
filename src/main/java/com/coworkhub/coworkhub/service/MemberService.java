package com.coworkhub.coworkhub.service;

import com.coworkhub.coworkhub.dto.MemberCreateRequest;
import com.coworkhub.coworkhub.dto.MemberResponse;
import com.coworkhub.coworkhub.dto.MemberUpdateRequest;
import com.coworkhub.coworkhub.enums.MemberStatus;
import com.coworkhub.coworkhub.enums.Role;
import java.util.List;

/** Contrato de la logica de negocio de Member. La implementacion esta en service.impl. */
public interface MemberService {

    /** Lista miembros con filtros opcionales por nombre (contiene) y por estado. */
    List<MemberResponse> search(String name, MemberStatus status);

    MemberResponse findById(Long id);

    /** Registra el miembro y su cuenta (rol MEMBER) a la vez. RN-11: documento, email y usuario unicos. */
    MemberResponse create(MemberCreateRequest r);

    MemberResponse update(Long id, MemberUpdateRequest r);

    /** Un miembro suspendido sigue existiendo pero no puede reservar (RN-05). */
    MemberResponse suspend(Long id);

    MemberResponse activate(Long id);

    /** RN-12: no se elimina un miembro con reservas. Si no tiene, se borra tambien su cuenta. */
    void delete(Long id);
}
