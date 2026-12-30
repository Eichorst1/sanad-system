CREATE DATABASE SanadDB;
GO
USE SanadDB;
GO

-- ============================================================
-- 1. STRONG ENTITIES
-- ============================================================

CREATE TABLE MEMBER (
    member_id          INT PRIMARY KEY ,
    full_name          NVARCHAR(100) NOT NULL,
    date_of_birth      DATE NOT NULL,
    phone_number       VARCHAR(20) NOT NULL,
    health_contact     NVARCHAR(100) NOT NULL,
    wake_up_time       TIME NOT NULL,
    safety_status      VARCHAR(10) NOT NULL DEFAULT 'Green'
                       CHECK (safety_status IN ('Green', 'Red')),
    street             NVARCHAR(150) NOT NULL,
    district           NVARCHAR(80) NOT NULL,
    city               NVARCHAR(50) NOT NULL DEFAULT 'Cairo',
    monitoring_status  VARCHAR(20) NOT NULL DEFAULT 'Active'
                       CHECK (monitoring_status IN ('Active', 'Paused', 'Inactive')),
    pause_expiry_time  DATETIME2 NULL,
    away_mode_status   BIT NOT NULL DEFAULT 0
);

CREATE TABLE FAMILY_CONTACT (
    contact_id    INT PRIMARY KEY,
    full_name     NVARCHAR(100) NOT NULL,
    phone_number  VARCHAR(20) NOT NULL,
    email         VARCHAR(120) NOT NULL,
    time_zone     VARCHAR(50) NOT NULL
);

CREATE TABLE AUDIO_MESSAGE (
    message_id       INT PRIMARY KEY,
    sent_timestamp   DATETIME2 NOT NULL,
    delivery_status  VARCHAR(20) NOT NULL
                     CHECK (delivery_status IN ('Queued', 'Sent', 'Delivered', 'Played', 'Failed')),
    audio_uri        VARCHAR(255) NOT NULL,
    contact_id       INT NOT NULL,
    member_id        INT NOT NULL,
    CONSTRAINT FK_Audio_Contact FOREIGN KEY (contact_id) REFERENCES FAMILY_CONTACT(contact_id),
    CONSTRAINT FK_Audio_Member  FOREIGN KEY (member_id)  REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

CREATE TABLE SUBSCRIPTION (
    subscription_id      INT PRIMARY KEY,
    plan_type            VARCHAR(30) NOT NULL
                         CHECK (plan_type IN ('Basic', 'Standard', 'Comprehensive')),
    start_date           DATE NOT NULL,
    monthly_fee          DECIMAL(10, 2) NOT NULL CHECK (monthly_fee >= 0), -- BR-15
    subscription_status  VARCHAR(20) NOT NULL
                         CHECK (subscription_status IN ('Active', 'Paused', 'Cancelled')),
    member_id            INT NOT NULL UNIQUE, -- 1:1 Covered_By
    contact_id           INT NOT NULL,
    CONSTRAINT FK_Sub_Member  FOREIGN KEY (member_id)  REFERENCES MEMBER(member_id),
    CONSTRAINT FK_Sub_Contact FOREIGN KEY (contact_id) REFERENCES FAMILY_CONTACT(contact_id)
);

CREATE TABLE INVOICE (
    invoice_id       INT PRIMARY KEY,
    issue_date       DATE NOT NULL,
    total_amount     DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0), -- BR-15
    payment_status   VARCHAR(20) NOT NULL
                     CHECK (payment_status IN ('Paid', 'Unpaid', 'Overdue')),
    subscription_id  INT NOT NULL,
    CONSTRAINT FK_Invoice_Sub FOREIGN KEY (subscription_id) REFERENCES SUBSCRIPTION(subscription_id)
);

CREATE TABLE CAREGIVER (
    caregiver_id          INT PRIMARY KEY,
    full_name             NVARCHAR(100) NOT NULL,
    phone_number          VARCHAR(20) NOT NULL,
    district              NVARCHAR(80) NOT NULL,
    daily_working_hours   DECIMAL(4, 2) NOT NULL DEFAULT 0
                          CHECK (daily_working_hours BETWEEN 0 AND 10), -- BR-11
    availability_status   VARCHAR(20) NOT NULL
                          CHECK (availability_status IN ('Available', 'OnVisit', 'Unavailable', 'OnLeave')),
    bg_check_expiry_date  DATE NOT NULL
);

CREATE TABLE PAYROLL (
    payroll_id          INT PRIMARY KEY,
    pay_period          VARCHAR(20) NOT NULL,
    total_hours_worked  DECIMAL(6, 2) NOT NULL CHECK (total_hours_worked >= 0), -- BR-15
    amount_paid         DECIMAL(10, 2) NOT NULL CHECK (amount_paid >= 0),       -- BR-15
    payment_date        DATE NULL,
    caregiver_id        INT NOT NULL,
    CONSTRAINT UQ_Caregiver_Period UNIQUE (caregiver_id, pay_period), -- BR-16
    CONSTRAINT FK_Payroll_Caregiver FOREIGN KEY (caregiver_id) REFERENCES CAREGIVER(caregiver_id)
);

CREATE TABLE VISIT (
    visit_id             INT PRIMARY KEY,
    visit_date           DATE NOT NULL,
    service_type         VARCHAR(30) NOT NULL
                         CHECK (service_type IN ('Shopping', 'Cleaning', 'Companionship')),
    visit_status         VARCHAR(20) NOT NULL
                         CHECK (visit_status IN ('Scheduled', 'Confirmed', 'InProgress', 'Completed', 'Cancelled', 'NoShow')),
    advance_notice_sent  BIT NOT NULL DEFAULT 0,
    visit_note           NVARCHAR(500) NULL,
    family_rating        INT NULL,
    start_time           TIME NOT NULL,
    end_time             TIME NOT NULL,
    check_in_code        VARCHAR(10) NOT NULL,
    check_out_code       VARCHAR(10) NOT NULL,
    check_in_time        DATETIME2 NULL,
    check_out_time       DATETIME2 NULL,
    member_id            INT NOT NULL,
    caregiver_id         INT NOT NULL,
    booked_by_contact_id INT NULL,
    CONSTRAINT CHK_Visit_SchedTime  CHECK (end_time > start_time), -- BR-12
    CONSTRAINT CHK_Visit_ActualTime CHECK (check_out_time IS NULL OR check_in_time IS NULL OR check_out_time > check_in_time), -- BR-12
    CONSTRAINT CHK_Visit_Rating     CHECK (family_rating IS NULL OR (family_rating BETWEEN 1 AND 5 AND visit_status = 'Completed')), -- BR-13
    CONSTRAINT FK_Visit_Member      FOREIGN KEY (member_id)            REFERENCES MEMBER(member_id),
    CONSTRAINT FK_Visit_Caregiver   FOREIGN KEY (caregiver_id)         REFERENCES CAREGIVER(caregiver_id),
    CONSTRAINT FK_Visit_Contact     FOREIGN KEY (booked_by_contact_id) REFERENCES FAMILY_CONTACT(contact_id)
);

CREATE TABLE HOME_HUB (
    hub_id             INT PRIMARY KEY,
    installation_date  DATE NOT NULL,
    battery_status     INT NOT NULL CHECK (battery_status BETWEEN 0 AND 100), -- BR-05
    power_status       VARCHAR(20) NOT NULL
                       CHECK (power_status IN ('MainsAvailable', 'PowerOutage')),
    connection_status  VARCHAR(20) NOT NULL
                       CHECK (connection_status IN ('Online', 'Offline')),
    voice_speed        DECIMAL(3, 2) NOT NULL DEFAULT 1.00,
    voice_pitch        DECIMAL(3, 2) NOT NULL DEFAULT 1.00,
    member_id          INT NOT NULL UNIQUE, -- 1:1 Has_Hub
    CONSTRAINT FK_Hub_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id)
);

CREATE TABLE SENSOR (
    sensor_id          INT PRIMARY KEY,
    serial_number      VARCHAR(50) NOT NULL UNIQUE, -- BR-06
    sensor_type        VARCHAR(20) NOT NULL
                       CHECK (sensor_type IN ('Motion', 'Door', 'FallDetector')),
    room               NVARCHAR(50) NOT NULL,
    installation_date  DATE NOT NULL,
    sensor_status      VARCHAR(20) NOT NULL
                       CHECK (sensor_status IN ('Active', 'Inactive', 'Faulty', 'Offline')),
    wear_status        VARCHAR(20) NOT NULL,
    hub_id             INT NOT NULL,
    CONSTRAINT CHK_Sensor_Wear CHECK (
        (sensor_type IN ('Motion', 'Door') AND wear_status = 'N/A') OR
        (sensor_type = 'FallDetector' AND wear_status IN ('Worn', 'Unworn', 'Charging'))
    ), -- BR-06
    CONSTRAINT FK_Sensor_Hub FOREIGN KEY (hub_id) REFERENCES HOME_HUB(hub_id)
);

CREATE TABLE SENSOR_EVENT (
    event_id         INT PRIMARY KEY,
    event_type       VARCHAR(30) NOT NULL
                     CHECK (event_type IN ('MotionDetected', 'DoorOpened', 'FallDetected', 'PendantUnworn')),
    event_timestamp  DATETIME2 NOT NULL,
    event_details    NVARCHAR(255) NULL,
    sensor_id        INT NOT NULL,
    CONSTRAINT FK_Event_Sensor FOREIGN KEY (sensor_id) REFERENCES SENSOR(sensor_id)
);

CREATE TABLE NEIGHBOR_VOLUNTEER (
    volunteer_id         INT PRIMARY KEY,
    full_name            NVARCHAR(100) NOT NULL,
    phone_number         VARCHAR(20) NOT NULL,
    district             NVARCHAR(80) NOT NULL,
    verification_status  VARCHAR(20) NOT NULL
                         CHECK (verification_status IN ('Pending', 'Verified', 'Inactive'))
);

CREATE TABLE ALERT (
    alert_id          INT PRIMARY KEY,
    alert_type        VARCHAR(30) NOT NULL
                      CHECK (alert_type IN ('HardFall', 'MorningInactivity', 'UnusualNightActivity', 'HubLowBattery', 'UnwornPendant')),
    alert_timestamp   DATETIME2 NOT NULL,
    speaker_response  VARCHAR(20) NOT NULL
                      CHECK (speaker_response IN ('ConfirmedFine', 'NoAnswer', 'NotApplicable')), -- BR-07
    alert_status      VARCHAR(20) NOT NULL
                      CHECK (alert_status IN ('Open', 'Escalated', 'Resolved', 'Closed')),
    escalation_level  INT NOT NULL CHECK (escalation_level BETWEEN 0 AND 3),
    outcome           VARCHAR(30) NULL
                      CHECK (outcome IN ('FalseAlarm', 'FamilyResolved', 'CaregiverHandled', 'EmergencyDispatched')),
    resolution_time   DATETIME2 NULL,
    dispatch_time     DATETIME2 NULL,
    service_number    VARCHAR(20) NULL,
    dispatch_status   VARCHAR(30) NULL,
    arrival_time      DATETIME2 NULL,
    member_id         INT NOT NULL,
    event_id          INT NULL,
    caregiver_id      INT NULL,
    CONSTRAINT FK_Alert_Member    FOREIGN KEY (member_id)    REFERENCES MEMBER(member_id),
    CONSTRAINT FK_Alert_Event     FOREIGN KEY (event_id)     REFERENCES SENSOR_EVENT(event_id),
    CONSTRAINT FK_Alert_Caregiver FOREIGN KEY (caregiver_id) REFERENCES CAREGIVER(caregiver_id)
);

-- Filtered unique index allows multiple timer-based alerts (event_id IS NULL) while keeping event_id 1:1
CREATE UNIQUE INDEX UX_Alert_EventID ON ALERT(event_id) WHERE event_id IS NOT NULL;

-- ============================================================
-- 2. WEAK ENTITIES
-- ============================================================

CREATE TABLE CONSENT (
    member_id       INT NOT NULL,
    consent_date    DATE NOT NULL,
    consent_status  VARCHAR(20) NOT NULL
                    CHECK (consent_status IN ('Pending', 'Active', 'Expired', 'Withdrawn')),
    review_date     DATE NOT NULL,
    expiry_date     DATE NOT NULL,
    video_call_uri  VARCHAR(255) NOT NULL,
    PRIMARY KEY (member_id, consent_date),
    CONSTRAINT CHK_Consent_Dates CHECK (expiry_date >= review_date), -- BR-03
    CONSTRAINT FK_Consent_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

CREATE TABLE WELLBEING_REPORT (
    member_id                INT NOT NULL,
    report_date              DATE NOT NULL,
    report_type              VARCHAR(20) NOT NULL CHECK (report_type IN ('Daily', 'Monthly')),
    safety_status            VARCHAR(10) NOT NULL CHECK (safety_status IN ('Green', 'Red')), -- BR-14
    sleep_status             VARCHAR(20) NOT NULL CHECK (sleep_status IN ('Normal', 'Irregular')),
    meal_status              VARCHAR(20) NOT NULL CHECK (meal_status IN ('AsExpected', 'MissedActivity')),
    visit_completion_status  VARCHAR(30) NOT NULL,
    activity_trend           NVARCHAR(255) NOT NULL,
    PRIMARY KEY (member_id, report_date, report_type),
    CONSTRAINT FK_Report_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

-- ============================================================
-- 3. BINARY M:N JUNCTION TABLES
-- ============================================================

CREATE TABLE HAS_CONTACT (
    member_id   INT NOT NULL,
    contact_id  INT NOT NULL,
    relation    NVARCHAR(50) NOT NULL,
    call_order  INT NOT NULL CHECK (call_order >= 1), -- BR-04
    PRIMARY KEY (member_id, contact_id),
    CONSTRAINT UQ_Member_CallOrder UNIQUE (member_id, call_order), -- BR-04
    CONSTRAINT FK_HasContact_Member  FOREIGN KEY (member_id)  REFERENCES MEMBER(member_id) ON DELETE CASCADE,
    CONSTRAINT FK_HasContact_Contact FOREIGN KEY (contact_id) REFERENCES FAMILY_CONTACT(contact_id)
);

CREATE TABLE ASSISTS_WITH (
    alert_id      INT NOT NULL,
    volunteer_id  INT NOT NULL,
    PRIMARY KEY (alert_id, volunteer_id),
    CONSTRAINT FK_Assists_Alert     FOREIGN KEY (alert_id)     REFERENCES ALERT(alert_id),
    CONSTRAINT FK_Assists_Volunteer FOREIGN KEY (volunteer_id) REFERENCES NEIGHBOR_VOLUNTEER(volunteer_id)
);

-- ============================================================
-- 4. MULTIVALUED ATTRIBUTE TABLES
-- ============================================================

CREATE TABLE MEMBER_PREFERRED_LANGUAGES (
    member_id           INT NOT NULL,
    preferred_language  NVARCHAR(40) NOT NULL,
    PRIMARY KEY (member_id, preferred_language),
    CONSTRAINT FK_MemLang_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

CREATE TABLE MEMBER_MEAL_TIMES (
    member_id  INT NOT NULL,
    meal_time  TIME NOT NULL,
    PRIMARY KEY (member_id, meal_time),
    CONSTRAINT FK_MemMeal_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

CREATE TABLE MEMBER_MEDICATION_SCHEDULE (
    member_id      INT NOT NULL,
    medicine_name  NVARCHAR(100) NOT NULL,
    reminder_time  TIME NOT NULL,
    instructions   NVARCHAR(255) NOT NULL,
    PRIMARY KEY (member_id, medicine_name, reminder_time),
    CONSTRAINT FK_MemMed_Member FOREIGN KEY (member_id) REFERENCES MEMBER(member_id) ON DELETE CASCADE
);

CREATE TABLE CAREGIVER_SKILLS (
    caregiver_id  INT NOT NULL,
    skill         NVARCHAR(80) NOT NULL,
    PRIMARY KEY (caregiver_id, skill),
    CONSTRAINT FK_CgSkill_Caregiver FOREIGN KEY (caregiver_id) REFERENCES CAREGIVER(caregiver_id) ON DELETE CASCADE
);

CREATE TABLE CAREGIVER_LANGUAGES (
    caregiver_id  INT NOT NULL,
    language      NVARCHAR(40) NOT NULL,
    PRIMARY KEY (caregiver_id, language),
    CONSTRAINT FK_CgLang_Caregiver FOREIGN KEY (caregiver_id) REFERENCES CAREGIVER(caregiver_id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 5. SAMPLE DATA (CAIRO OPERATIONS)
-- ============================================================

INSERT INTO MEMBER (member_id, full_name, date_of_birth, phone_number, health_contact, wake_up_time, safety_status, street, district, city, monitoring_status, pause_expiry_time, away_mode_status)
VALUES
(101, N'Nadia El-Sayed',     '1946-04-12', '+201001112233', N'Dr. Hany Mansour (+201009998877)', '07:30', 'Green', N'14 Road 9',          N'Maadi',       N'Cairo', 'Active', NULL, 0),
(102, N'Mahmoud Abdel-Nasser','1941-11-03', '+201002223344', N'Dr. Mona Fawzy (+201118887766)',   '08:00', 'Red',   N'28 El-Merghany St',  N'Heliopolis',  N'Cairo', 'Active', NULL, 0),
(103, N'Samira Khedr',       '1949-07-19', '+201003334455', N'Dr. Tarek Zaki (+201227776655)',   '07:00', 'Green', N'9 Brazil St',        N'Zamalek',     N'Cairo', 'Active', NULL, 0),
(104, N'Kamal El-Din',       '1944-02-25', '+201004445566', N'Dr. Hany Mansour (+201009998877)', '08:15', 'Green', N'42 South 90th St',   N'New Cairo',   N'Cairo', 'Paused', DATEADD(HOUR, 12, GETDATE()), 0),
(105, N'Laila Mostafa',      '1951-09-08', '+201005556677', N'Dr. Dina Selim (+201006665544)',   '07:45', 'Green', N'5 El-Tahrir Sq',     N'Dokki',       N'Cairo', 'Active', NULL, 1);

INSERT INTO FAMILY_CONTACT (contact_id, full_name, phone_number, email, time_zone)
VALUES
(201, N'Karim El-Sayed',    '+971501234567', 'karim.elsayed@email.com',   'Asia/Dubai'),
(202, N'Yasmine El-Sayed',  '+201007778899', 'yasmine.elsayed@email.com', 'Africa/Cairo'),
(203, N'Tamer Abdel-Nasser','+447700900123', 'tamer.nasser@email.co.uk',  'Europe/London'),
(204, N'Dalia Khedr',       '+14165550199',  'dalia.khedr@email.ca',      'America/Toronto'),
(205, N'Rami El-Din',       '+966501112233', 'rami.eldin@email.sa',       'Asia/Riyadh');

INSERT INTO HAS_CONTACT (member_id, contact_id, relation, call_order)
VALUES
(101, 201, N'Son',      1),
(101, 202, N'Daughter', 2),
(102, 203, N'Son',      1),
(103, 204, N'Daughter', 1),
(104, 205, N'Son',      1),
(105, 202, N'Niece',    1);

INSERT INTO CONSENT (member_id, consent_date, consent_status, review_date, expiry_date, video_call_uri)
VALUES
(101, '2026-07-01', 'Active', '2026-07-01', '2027-01-01', 'https://sanad.care/consent/101-202607'),
(102, '2026-08-15', 'Active', '2026-08-15', '2027-02-15', 'https://sanad.care/consent/102-202608'),
(103, '2026-09-10', 'Active', '2026-09-10', '2027-03-10', 'https://sanad.care/consent/103-202609'),
(104, '2026-06-20', 'Active', '2026-06-20', '2026-12-20', 'https://sanad.care/consent/104-202606'),
(105, '2026-10-01', 'Active', '2026-10-01', '2027-04-01', 'https://sanad.care/consent/105-202610');

INSERT INTO AUDIO_MESSAGE (message_id, sent_timestamp, delivery_status, audio_uri, contact_id, member_id)
VALUES
(301, '2026-12-14 09:15:00', 'Played',    's3://sanad-audio/msg301.mp3', 201, 101),
(302, '2026-12-14 18:30:00', 'Delivered', 's3://sanad-audio/msg302.mp3', 203, 102),
(303, '2026-12-15 08:05:00', 'Played',    's3://sanad-audio/msg303.mp3', 204, 103),
(304, '2026-12-15 11:20:00', 'Sent',      's3://sanad-audio/msg304.mp3', 205, 104);

INSERT INTO HOME_HUB (hub_id, installation_date, battery_status, power_status, connection_status, voice_speed, voice_pitch, member_id)
VALUES
(401, '2026-01-15', 95, 'MainsAvailable', 'Online', 0.95, 1.00, 101),
(402, '2026-02-10', 42, 'PowerOutage',    'Online', 0.90, 1.05, 102),
(403, '2026-03-05', 88, 'MainsAvailable', 'Online', 1.00, 1.00, 103),
(404, '2026-04-18', 79, 'MainsAvailable', 'Online', 0.95, 0.95, 104);

INSERT INTO SENSOR (sensor_id, serial_number, sensor_type, room, installation_date, sensor_status, wear_status, hub_id)
VALUES
(501, 'SN-MOT-1001', 'Motion',       N'Living Room', '2026-01-15', 'Active', 'N/A',      401),
(502, 'SN-DOR-1002', 'Door',         N'Front Door',  '2026-01-15', 'Active', 'N/A',      401),
(503, 'SN-FAL-1003', 'FallDetector', N'Bedroom',     '2026-01-15', 'Active', 'Worn',     401),
(504, 'SN-FAL-2001', 'FallDetector', N'Bathroom',    '2026-02-10', 'Active', 'Worn',     402),
(505, 'SN-MOT-2002', 'Motion',       N'Kitchen',     '2026-02-10', 'Active', 'N/A',      402),
(506, 'SN-FAL-3001', 'FallDetector', N'Living Room', '2026-03-05', 'Active', 'Charging', 403),
(507, 'SN-MOT-4001', 'Motion',       N'Hallway',     '2026-04-18', 'Active', 'N/A',      404);

INSERT INTO SENSOR_EVENT (event_id, event_type, event_timestamp, event_details, sensor_id)
VALUES
(601, 'MotionDetected', '2026-12-15 07:35:00', N'Normal morning movement',        501),
(602, 'FallDetected',   '2026-12-15 09:10:00', N'High-impact fall detected',      504),
(603, 'PendantUnworn',  '2026-12-15 10:00:00', N'Pendant placed on dock > 2 hrs', 506),
(604, 'DoorOpened',     '2026-12-15 12:15:00', N'Front door opened briefly',      502);

INSERT INTO CAREGIVER (caregiver_id, full_name, phone_number, district, daily_working_hours, availability_status, bg_check_expiry_date)
VALUES
(701, N'Salma Ibrahim',   '+201011223344', N'Maadi',      6.50, 'Available', '2027-06-30'),
(702, N'Mostafa Hassan',  '+201022334455', N'Heliopolis', 8.00, 'OnVisit',   '2027-05-15'),
(703, N'Heba El-Gendy',   '+201033445566', N'Zamalek',    4.00, 'Available', '2027-08-20'),
(704, N'Khaled Mansour',  '+201044556677', N'New Cairo',  5.50, 'Available', '2027-04-10');

INSERT INTO NEIGHBOR_VOLUNTEER (volunteer_id, full_name, phone_number, district, verification_status)
VALUES
(801, N'Amr Farouk',   '+201112223344', N'Maadi',      'Verified'),
(802, N'Noha Shawky',  '+201122334455', N'Heliopolis', 'Verified'),
(803, N'Sherif Adel',  '+201133445566', N'Zamalek',    'Pending');

INSERT INTO ALERT (alert_id, alert_type, alert_timestamp, speaker_response, alert_status, escalation_level, outcome, resolution_time, dispatch_time, service_number, dispatch_status, arrival_time, member_id, event_id, caregiver_id)
VALUES
(901, 'HardFall',          '2026-12-15 09:10:05', 'NoAnswer',      'Escalated', 3, 'EmergencyDispatched', NULL,                  '2026-12-15 09:11:40', '123', 'AmbulanceDispatched', '2026-12-15 09:28:00', 102, 602,  702),
(902, 'UnwornPendant',     '2026-12-15 10:00:10', 'ConfirmedFine', 'Resolved',  0, 'FalseAlarm',          '2026-12-15 10:03:00', NULL,                  NULL,  NULL,                  NULL,                  103, 603,  NULL),
(903, 'MorningInactivity', '2026-12-14 09:30:00', 'NoAnswer',      'Closed',    2, 'CaregiverHandled',    '2026-12-14 10:15:00', '2026-12-14 09:46:00', NULL,  'CaregiverArrived',    '2026-12-14 10:08:00', 101, NULL, 701),
(904, 'HubLowBattery',     '2026-12-15 09:20:00', 'NotApplicable', 'Open',      1, NULL,                  NULL,                  NULL,                  NULL,  NULL,                  NULL,                  102, NULL, NULL);

INSERT INTO ASSISTS_WITH (alert_id, volunteer_id)
VALUES
(903, 801),
(904, 802);

INSERT INTO VISIT (visit_id, visit_date, service_type, visit_status, advance_notice_sent, visit_note, family_rating, start_time, end_time, check_in_code, check_out_code, check_in_time, check_out_time, member_id, caregiver_id, booked_by_contact_id)
VALUES
(5001, '2026-12-10', 'Companionship', 'Completed', 1, N'Checked vitals and walked in garden.',     5, '10:00', '12:00', 'CHK101', 'OUT101', '2026-12-10 10:02:00', '2026-12-10 12:01:00', 101, 701, 201),
(5002, '2026-12-12', 'Shopping',      'Completed', 1, N'Bought weekly groceries and pharmacy refill.',5, '11:00', '13:30', 'CHK102', 'OUT102', '2026-12-12 11:00:00', '2026-12-12 13:28:00', 102, 702, 203),
(5003, '2026-12-14', 'Cleaning',      'Completed', 1, N'Sanitized kitchen and living room.',       4, '09:00', '11:30', 'CHK103', 'OUT103', '2026-12-14 09:05:00', '2026-12-14 11:30:00', 103, 703, 204),
(5004, '2026-12-15', 'Companionship', 'InProgress',1, N'Post-fall wellness follow-up.',            NULL, '14:00', '16:00', 'CHK104', 'OUT104', '2026-12-15 14:01:00', NULL,              102, 702, 203),
(5005, '2026-12-20', 'Shopping',      'Scheduled', 1, N'Scheduled weekly grocery run.',          NULL, '10:30', '12:30', 'CHK105', 'OUT105', NULL,                  NULL,                  104, 704, 205);

INSERT INTO WELLBEING_REPORT (member_id, report_date, report_type, safety_status, sleep_status, meal_status, visit_completion_status, activity_trend)
VALUES
(101, '2026-12-15', 'Daily',   'Green', 'Normal',    'AsExpected',     'All Visits Completed',   N'Stable daily movement across living room and kitchen.'),
(102, '2026-12-15', 'Daily',   'Red',   'Irregular', 'MissedActivity', 'Follow-Up In Progress',  N'Hard fall alert escalated at 09:10; caregiver on site.'),
(103, '2026-12-15', 'Daily',   'Green', 'Normal',    'AsExpected',     'All Visits Completed',   N'Consistent routine; pendant docked during midday nap.'),
(101, '2026-12-01', 'Monthly', 'Green', 'Normal',    'AsExpected',     '100% Completed (8/8)',   N'3-month mobility index improved by 8%.');

INSERT INTO SUBSCRIPTION (subscription_id, plan_type, start_date, monthly_fee, subscription_status, member_id, contact_id)
VALUES
(6001, 'Comprehensive', '2026-01-15', 4500.00, 'Active', 101, 201),
(6002, 'Comprehensive', '2026-02-10', 4800.00, 'Active', 102, 203),
(6003, 'Standard',      '2026-03-05', 3200.00, 'Active', 103, 204),
(6004, 'Basic',         '2026-04-18', 2100.00, 'Paused', 104, 205);

INSERT INTO INVOICE (invoice_id, issue_date, total_amount, payment_status, subscription_id)
VALUES
(7001, '2026-12-01', 4500.00, 'Paid',    6001),
(7002, '2026-12-01', 4800.00, 'Overdue', 6002),
(7003, '2026-12-01', 3200.00, 'Paid',    6003),
(7004, '2026-12-01', 2100.00, 'Unpaid',  6004);

INSERT INTO PAYROLL (payroll_id, pay_period, total_hours_worked, amount_paid, payment_date, caregiver_id)
VALUES
(8001, '2026-11', 142.00, 17040.00, '2026-12-03', 701),
(8002, '2026-11', 160.00, 19200.00, '2026-12-03', 702),
(8003, '2026-11', 118.50, 14220.00, '2026-12-03', 703),
(8004, '2026-11', 130.00, 15600.00, '2026-12-03', 704);

INSERT INTO MEMBER_PREFERRED_LANGUAGES VALUES (101, N'Arabic'), (101, N'French'), (102, N'Arabic'), (103, N'Arabic'), (103, N'English');
INSERT INTO MEMBER_MEAL_TIMES VALUES (101, '08:30'), (101, '14:00'), (101, '20:00'), (102, '09:00'), (102, '14:30');
INSERT INTO MEMBER_MEDICATION_SCHEDULE VALUES
(101, N'Concor 5mg',   '08:00', N'Take 1 tablet after breakfast'),
(102, N'Janumet 50mg', '09:00', N'Take with morning meal'),
(103, N'Lipitor 20mg', '21:00', N'Take 1 tablet before sleep');
INSERT INTO CAREGIVER_SKILLS VALUES (701, N'Geriatric First Aid'), (701, N'Dementia Support'), (702, N'Fall Response'), (703, N'Mobility Assistance');
INSERT INTO CAREGIVER_LANGUAGES VALUES (701, N'Arabic'), (701, N'English'), (702, N'Arabic'), (703, N'Arabic'), (703, N'French');
GO