-- ============================================================
-- import.sql: datos de prueba de CoWorkHub (se ejecuta solo con ddl-auto=create)
-- Cada sentencia va en UNA linea y termina en ;
-- Usuarios de prueba: admin/admin123, recepcion/recep123, ana/ana123, carlos/carlos123
-- ============================================================

-- Sedes (2)
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'Sede Centro', 'Cucuta', 'Avenida 5 #10-20', '07:00:00', '20:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'Sede Norte', 'Cucuta', 'Calle 15 #3-45', '08:00:00', '18:00:00');

-- Equipamiento (4)
INSERT INTO equipment (id, name) VALUES (1, 'Proyector');
INSERT INTO equipment (id, name) VALUES (2, 'Pizarra');
INSERT INTO equipment (id, name) VALUES (3, 'Videoconferencia');
INSERT INTO equipment (id, name) VALUES (4, 'Aire acondicionado');

-- Servicios adicionales (3)
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Cafe y bebidas', 8000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Impresiones', 500.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Servicio de catering', 30000.00);

-- Planes de membresia (3)
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Basico', 10, 10, 2);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Profesional', 30, 20, 5);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Empresarial', 80, 30, 10);

-- Salas (6, la 6 esta inactiva)
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 10, 40000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Sala Pamplona', 'MEETING_ROOM', 6, 30000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Oficina Privada 1', 'PRIVATE_OFFICE', 4, 35000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Escritorio Flex', 'DESK', 1, 8000.00, 1, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Sala Catatumbo', 'MEETING_ROOM', 12, 50000.00, 1, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (6, 'Oficina Privada 2', 'PRIVATE_OFFICE', 3, 28000.00, 0, 2);

-- Equipamiento de cada sala (tabla intermedia room_equipment)
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (6, 2);

-- Cuentas de usuario (4). Contrasenas codificadas con BCrypt
INSERT INTO user_accounts (id, username, password, role) VALUES (1, 'admin', '$2a$10$8q/G.PPPvuGoOOG6l16X1ucjNeFhWr9g118EfTba78XhFtdUrIYn6', 'ADMIN');
INSERT INTO user_accounts (id, username, password, role) VALUES (2, 'recepcion', '$2a$10$LYqtkmW3ciGGN9QTcUnXn.xpLNEG0SRYI6sP6CmouhY/S1sM36X3C', 'RECEPTIONIST');
INSERT INTO user_accounts (id, username, password, role) VALUES (3, 'ana', '$2a$10$tgyGpkLF2DBCk2Tqb53pEeQmGAxiWTYwfgPHB1N8c7qGvcXZQelZ2', 'MEMBER');
INSERT INTO user_accounts (id, username, password, role) VALUES (4, 'carlos', '$2a$10$V9WiVYJUcIcFXqyED7IvTOKJkH/vmPIiFgIcm9EV2HxbQ0pwzuW8W', 'MEMBER');

-- Miembros (5, el 4 esta suspendido; Ana y Carlos tienen cuenta)
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id, user_account_id) VALUES (1, '1090123456', 'Ana Gomez', 'ana@coworkhub.com', 'ACTIVE', 1, 3);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id, user_account_id) VALUES (2, '1090234567', 'Carlos Ruiz', 'carlos@coworkhub.com', 'ACTIVE', 2, 4);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id, user_account_id) VALUES (3, '1090345678', 'Laura Mendoza', 'laura@coworkhub.com', 'ACTIVE', 2, NULL);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id, user_account_id) VALUES (4, '1090456789', 'Pedro Vargas', 'pedro@coworkhub.com', 'SUSPENDED', 1, NULL);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id, user_account_id) VALUES (5, '1090567890', 'Sofia Rojas', 'sofia@coworkhub.com', 'ACTIVE', 3, NULL);

-- Reservas (15) en distintos estados. Las fechas se calculan a partir de hoy (CURDATE)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (1, TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '11:00:00'), 5, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (2, TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '14:00:00'), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '16:00:00'), 4, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (3, TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '13:00:00'), 8, 'COMPLETED', 0.00, 24000.00, 24000.00, 0.00, 5, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (4, TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '17:00:00'), 1, 'COMPLETED', 43200.00, 0.00, 43200.00, 0.00, 4, 4);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (5, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '12:00:00'), 6, 'CANCELLED', 0.00, 0.00, 0.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (6, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:00:00'), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '17:00:00'), 4, 'CANCELLED', 60000.00, 0.00, 30000.00, 30000.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (7, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:00:00'), 9, 'CANCELLED', 0.00, 0.00, 0.00, 0.00, 5, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (8, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'), 6, 'PENDING', 0.00, 0.00, 0.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (9, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '10:30:00'), 4, 'PENDING', 0.00, 0.00, 0.00, 0.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (10, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '16:00:00'), 3, 'PENDING', 0.00, 0.00, 0.00, 0.00, 3, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (11, TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '12:00:00'), 10, 'PENDING', 0.00, 55000.00, 55000.00, 0.00, 5, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (12, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '16:00:00'), 8, 'CONFIRMED', 0.00, 30000.00, 30000.00, 0.00, 1, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (13, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '08:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '12:00:00'), 1, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, 4, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (14, TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '11:00:00'), TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '13:00:00'), 5, 'CONFIRMED', 0.00, 32000.00, 32000.00, 0.00, 2, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (15, TIMESTAMP(CURDATE() + INTERVAL 8 DAY, '15:00:00'), TIMESTAMP(CURDATE() + INTERVAL 8 DAY, '18:00:00'), 12, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, 5, 2);

-- Servicios de las reservas (booking_items). applied_unit_price es el precio vigente al agregarlo
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (1, 3, 8000.00, 3, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (2, 50, 500.00, 11, 2);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (3, 1, 30000.00, 11, 3);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (4, 4, 8000.00, 14, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (5, 1, 30000.00, 12, 3);
