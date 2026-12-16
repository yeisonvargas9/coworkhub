package com.coworkhub.coworkhub.service.impl;

import com.coworkhub.coworkhub.config.BookingRules;
import com.coworkhub.coworkhub.dto.BookingCreateRequest;
import com.coworkhub.coworkhub.dto.BookingResponse;
import com.coworkhub.coworkhub.dto.BookingServiceRequest;
import com.coworkhub.coworkhub.entity.AdditionalService;
import com.coworkhub.coworkhub.entity.Booking;
import com.coworkhub.coworkhub.entity.BookingItem;
import com.coworkhub.coworkhub.entity.Location;
import com.coworkhub.coworkhub.entity.Member;
import com.coworkhub.coworkhub.entity.Room;
import com.coworkhub.coworkhub.enums.BookingStatus;
import com.coworkhub.coworkhub.enums.MemberStatus;
import com.coworkhub.coworkhub.exception.BadRequestException;
import com.coworkhub.coworkhub.exception.BusinessException;
import com.coworkhub.coworkhub.exception.ResourceNotFoundException;
import com.coworkhub.coworkhub.repository.AdditionalServiceRepository;
import com.coworkhub.coworkhub.repository.BookingRepository;
import com.coworkhub.coworkhub.repository.MemberRepository;
import com.coworkhub.coworkhub.repository.RoomRepository;
import com.coworkhub.coworkhub.service.BookingCostCalculator;
import com.coworkhub.coworkhub.service.BookingService;
import com.coworkhub.coworkhub.service.CancellationPolicy;
import com.coworkhub.coworkhub.service.ConsumptionService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Logica de negocio de las reservas. Aqui viven las reglas RN-01 a RN-10.
 * Todas las escrituras son @Transactional: si algo falla, no se guarda nada.
 */
@Service
public class BookingServiceImpl implements BookingService {

    /** Estados que ocupan la sala y cuentan como reserva activa. */
    private static final List<BookingStatus> ACTIVE = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final MemberRepository memberRepository;
    private final AdditionalServiceRepository serviceRepository;
    private final BookingCostCalculator costCalculator;
    private final ConsumptionService consumptionService;
    private final CancellationPolicy cancellationPolicy;
    private final BookingRules rules;
    private final Clock clock;

    public BookingServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
                              MemberRepository memberRepository, AdditionalServiceRepository serviceRepository,
                              BookingCostCalculator costCalculator, ConsumptionService consumptionService,
                              CancellationPolicy cancellationPolicy, BookingRules rules,
                              @Qualifier("systemClock") Clock clock) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.memberRepository = memberRepository;
        this.serviceRepository = serviceRepository;
        this.costCalculator = costCalculator;
        this.consumptionService = consumptionService;
        this.cancellationPolicy = cancellationPolicy;
        this.rules = rules;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ crear

    @Override
    @Transactional
    public BookingResponse create(BookingCreateRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime start = request.startTime();
        LocalDateTime end = request.endTime();

        // Se bloquea la fila de la sala: dos solicitudes simultaneas para la misma sala se turnan (RN-01).
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("La sala " + request.roomId() + " no existe"));
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("El miembro " + request.memberId() + " no existe"));

        validateDuration(start, end);                         // RN-02
        validateSchedule(room.getLocation(), start, end, now); // RN-03
        validateRoom(room, request.attendees());               // RN-04
        validateMemberActive(member);                          // RN-05
        validateActiveLimit(member, now);                      // RN-06
        validateNoOverlap(room, start, end);                   // RN-01

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setMember(member);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setAttendees(request.attendees());
        booking.setStatus(BookingStatus.PENDING);

        // Servicios adicionales: si llega el mismo servicio dos veces, se suman las cantidades.
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        if (request.services() != null) {
            for (BookingServiceRequest s : request.services()) {
                quantities.merge(s.serviceId(), s.quantity(), Integer::sum);
            }
        }
        quantities.forEach((serviceId, quantity) -> {
            AdditionalService service = getServiceOrThrow(serviceId);
            booking.addItem(newItem(service, quantity));
        });

        // RN-07: costo de la sala segun las horas que el plan aun incluye en el mes de la reserva.
        BigDecimal bookingHours = costCalculator.hoursBetween(start, end);
        BigDecimal usedHours = consumptionService.usedHours(member.getId(), YearMonth.from(start));
        booking.setRoomCost(costCalculator.roomCost(room, member.getMembershipPlan(), bookingHours, usedHours));
        recalculateTotals(booking);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ------------------------------------------------------------------ consultar

    @Override
    @Transactional(readOnly = true)
    public BookingResponse findById(Long id) {
        return BookingResponse.from(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status) {
        if (roomId == null && date != null) {
            throw new BadRequestException("El filtro 'fecha' se usa junto con 'salaId'");
        }
        List<Booking> bookings;
        if (memberId != null) {
            bookings = bookingRepository.findByMemberIdOrderByStartTimeDesc(memberId);
        } else if (roomId != null && date != null) {
            bookings = bookingRepository.findByRoomIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
                    roomId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        } else if (roomId != null) {
            bookings = bookingRepository.findByRoomIdOrderByStartTimeDesc(roomId);
        } else if (status != null) {
            bookings = bookingRepository.findByStatusOrderByStartTimeDesc(status);
        } else {
            bookings = bookingRepository.findAllByOrderByStartTimeDesc();
        }
        return bookings.stream()
                .filter(b -> status == null || b.getStatus() == status)
                .map(BookingResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Long findOwnerMemberId(Long bookingId) {
        return getOrThrow(bookingId).getMember().getId();
    }

    // ------------------------------------------------------------------ servicios (RN-10)

    @Override
    @Transactional
    public BookingResponse addService(Long bookingId, BookingServiceRequest request) {
        Booking booking = getOrThrow(bookingId);
        requirePending(booking);
        AdditionalService service = getServiceOrThrow(request.serviceId());

        BookingItem existing = findItem(booking, service.getId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.quantity());
        } else {
            booking.addItem(newItem(service, request.quantity()));
        }
        recalculateTotals(booking);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void removeService(Long bookingId, Long serviceId) {
        Booking booking = getOrThrow(bookingId);
        requirePending(booking);
        BookingItem item = findItem(booking, serviceId);
        if (item == null) {
            throw new ResourceNotFoundException("La reserva " + bookingId + " no tiene el servicio " + serviceId);
        }
        booking.removeItem(item); // orphanRemoval lo borra de la base de datos
        recalculateTotals(booking);
        bookingRepository.save(booking);
    }

    // ------------------------------------------------------------------ estados (RN-08, RN-09)

    @Override
    @Transactional
    public BookingResponse confirm(Long id) {
        Booking booking = getOrThrow(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("RN-09",
                    "Solo se puede confirmar una reserva PENDING (estado actual: " + booking.getStatus() + ")");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse complete(Long id) {
        Booking booking = getOrThrow(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("RN-09",
                    "Solo se puede completar una reserva CONFIRMED (estado actual: " + booking.getStatus() + ")");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = getOrThrow(id);
        if (!ACTIVE.contains(booking.getStatus())) {
            throw new BusinessException("RN-09",
                    "Solo se puede cancelar una reserva PENDING o CONFIRMED (estado actual: " + booking.getStatus() + ")");
        }
        Duration timeUntilStart = Duration.between(LocalDateTime.now(clock), booking.getStartTime());
        BigDecimal fee = cancellationPolicy.calculateFee(timeUntilStart, booking.getRoomCost()); // RN-08
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationFee(fee);
        booking.setTotalCost(fee); // lo unico que el miembro debe pagar es el cargo de cancelacion
        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ------------------------------------------------------------------ reglas de creacion

    /** RN-02: dura entre 30 min y 8 h, en multiplos de 30 min, y empieza y termina el mismo dia. */
    private void validateDuration(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BadRequestException("La hora de fin debe ser posterior a la hora de inicio");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new BusinessException("RN-02", "La reserva debe empezar y terminar el mismo día");
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < rules.getMinDurationMinutes() || minutes > rules.getMaxDurationMinutes()) {
            throw new BusinessException("RN-02", "La reserva debe durar entre " + rules.getMinDurationMinutes()
                    + " minutos y " + (rules.getMaxDurationMinutes() / 60) + " horas");
        }
        if (minutes % rules.getSlotMinutes() != 0) {
            throw new BusinessException("RN-02",
                    "La duración debe ser múltiplo de " + rules.getSlotMinutes() + " minutos");
        }
    }

    /** RN-03: dentro del horario de la sede, en el futuro y con al menos 1 h de anticipacion. */
    private void validateSchedule(Location location, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start.toLocalTime().isBefore(location.getOpeningTime())
                || end.toLocalTime().isAfter(location.getClosingTime())) {
            throw new BusinessException("RN-03", "La reserva debe estar dentro del horario de la sede ("
                    + location.getOpeningTime() + " a " + location.getClosingTime() + ")");
        }
        if (!start.isAfter(now)) {
            throw new BusinessException("RN-03", "La reserva debe ser en el futuro");
        }
        if (start.isBefore(now.plusHours(rules.getMinAdvanceHours()))) {
            throw new BusinessException("RN-03",
                    "La reserva debe hacerse con al menos " + rules.getMinAdvanceHours() + " hora(s) de anticipación");
        }
    }

    /** RN-04: la sala debe estar activa y los asistentes no pueden superar su capacidad. */
    private void validateRoom(Room room, Integer attendees) {
        if (!Boolean.TRUE.equals(room.getActive())) {
            throw new BusinessException("RN-04", "La sala no está activa");
        }
        if (attendees > room.getCapacity()) {
            throw new BusinessException("RN-04",
                    "Los asistentes (" + attendees + ") superan la capacidad de la sala (" + room.getCapacity() + ")");
        }
    }

    /** RN-05: solo reserva un miembro ACTIVE. */
    private void validateMemberActive(Member member) {
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessException("RN-05", "El miembro está suspendido y no puede reservar");
        }
    }

    /** RN-06: no puede tener mas reservas activas futuras que las que permite su plan. */
    private void validateActiveLimit(Member member, LocalDateTime now) {
        long active = bookingRepository.countByMemberIdAndStatusInAndStartTimeAfter(member.getId(), ACTIVE, now);
        int max = member.getMembershipPlan().getMaxActiveBookings();
        if (active >= max) {
            throw new BusinessException("RN-06",
                    "El miembro ya tiene " + active + " reservas activas y su plan permite máximo " + max);
        }
    }

    /** RN-01: la sala no puede tener dos reservas PENDING o CONFIRMED que se crucen. */
    private void validateNoOverlap(Room room, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsOverlap(room.getId(), ACTIVE, start, end)) {
            throw new BusinessException("RN-01", "La sala ya está reservada en ese horario");
        }
    }

    // ------------------------------------------------------------------ utilidades

    private void requirePending(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("RN-10", "Los servicios solo se pueden cambiar mientras la reserva está PENDING");
        }
    }

    /** El precio vigente del servicio se guarda en appliedUnitPrice (RN-07). */
    private BookingItem newItem(AdditionalService service, Integer quantity) {
        BookingItem item = new BookingItem();
        item.setAdditionalService(service);
        item.setQuantity(quantity);
        item.setAppliedUnitPrice(service.getUnitPrice());
        return item;
    }

    private BookingItem findItem(Booking booking, Long serviceId) {
        return booking.getItems().stream()
                .filter(i -> i.getAdditionalService().getId().equals(serviceId))
                .findFirst()
                .orElse(null);
    }

    private void recalculateTotals(Booking booking) {
        booking.setServicesCost(costCalculator.servicesCost(booking.getItems()));
        booking.setTotalCost(booking.getRoomCost().add(booking.getServicesCost()));
    }

    private Booking getOrThrow(Long id) {
        return bookingRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La reserva " + id + " no existe"));
    }

    private AdditionalService getServiceOrThrow(Long serviceId) {
        return serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("El servicio adicional " + serviceId + " no existe"));
    }
}
