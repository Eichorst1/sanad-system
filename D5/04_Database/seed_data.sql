-- Sample seed data for Deliverable 5 (UC-E06 and UC-E08)

INSERT INTO members (
    member_id, name, phone, age, address, street, district, city,
    health_contact, monitoring_status, speaker_language
) VALUES
('MEM-01', 'Hajja Fatma', '01001112233', 78, '14 Road 9, Maadi', 'Road 9', 'Maadi', 'Cairo', 'Dr. Sami', 'ACTIVE', 'Arabic'),
('MEM-02', 'Ustaz Mahmoud', '01004445566', 81, '8 Brazil St, Zamalek', 'Brazil St', 'Zamalek', 'Cairo', 'Dr. Nadia', 'ACTIVE', 'Arabic'),
('MEM-03', 'Sayeda Nadia', '01007778899', 75, '22 El-Mirghany, Heliopolis', 'El-Mirghany', 'Heliopolis', 'Cairo', 'Dr. Karim', 'ACTIVE', 'Arabic');

INSERT INTO caregivers (
    caregiver_id, name, phone, skills, languages, district,
    availability_status, background_check_expiry, daily_verified_hours
) VALUES
('CG-01', 'Nadia Samir', '01112223344', 'Companionship,Medication Support,Shopping', 'Arabic,English', 'Maadi', 'AVAILABLE', '2027-06-30', 4.0),
('CG-02', 'Heba Mostafa', '01115556677', 'Companionship,Mobility Assistance', 'Arabic', 'Maadi', 'AVAILABLE', '2027-08-15', 5.0),
('CG-03', 'Karim Adel', '01118889900', 'Shopping,Cleaning,Companionship', 'Arabic,English', 'Zamalek', 'AVAILABLE', '2027-05-01', 2.0),
('CG-04', 'Salma Hassan', '01119990011', 'Cleaning,Companionship', 'Arabic', 'Heliopolis', 'AVAILABLE', '2027-09-10', 0.0);

INSERT INTO visits (
    visit_id, member_id, caregiver_id, visit_type, visit_date,
    scheduled_time, scheduled_end_time, service_type, status,
    check_in_code, check_out_code, check_in_time, check_out_time,
    verified_hours, visit_note, payroll_finalized
) VALUES
('VST-2048', 'MEM-01', NULL, 'Scheduled', '2026-12-27', '10:00', '12:00', 'Companionship', 'UNASSIGNED', NULL, NULL, NULL, NULL, 0.0, NULL, 0),
('VST-2049', 'MEM-02', NULL, 'Scheduled', '2026-12-27', '14:00', '16:00', 'Shopping', 'UNASSIGNED', NULL, NULL, NULL, NULL, 0.0, NULL, 0),
('VST-2050', 'MEM-03', NULL, 'Scheduled', '2026-12-28', '09:30', '11:30', 'Cleaning', 'UNASSIGNED', NULL, NULL, NULL, NULL, 0.0, NULL, 0),
('VST-2041', 'MEM-01', 'CG-01', 'Scheduled', '2026-12-27', '08:00', '10:00', 'Companionship', 'IN_PROGRESS', '482910', '739104', '2026-12-27T08:02:00', NULL, 0.0, NULL, 0),
('VST-2042', 'MEM-01', 'CG-01', 'Scheduled', '2026-12-27', '13:00', '17:00', 'Shopping', 'ASSIGNED', '112233', '445566', NULL, NULL, 0.0, NULL, 0),
('VST-2043', 'MEM-01', 'CG-02', 'Scheduled', '2026-12-27', '07:00', '16:00', 'Companionship', 'ASSIGNED', '223344', '556677', NULL, NULL, 0.0, NULL, 0),
('VST-2044', 'MEM-02', 'CG-03', 'Scheduled', '2026-12-27', '10:00', '12:00', 'Shopping', 'IN_PROGRESS', '334455', '667788', '2026-12-27T10:05:00', NULL, 0.0, NULL, 0);
