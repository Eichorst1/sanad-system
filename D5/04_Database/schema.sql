-- schema for (UC-E06 and UC-E08)

CREATE TABLE IF NOT EXISTS members (
    member_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    phone TEXT,
    age INTEGER,
    address TEXT,
    street TEXT,
    district TEXT,
    city TEXT,
    health_contact TEXT,
    monitoring_status TEXT,
    speaker_language TEXT
);

CREATE TABLE IF NOT EXISTS caregivers (
    caregiver_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    phone TEXT,
    skills TEXT,
    languages TEXT,
    district TEXT,
    availability_status TEXT,
    background_check_expiry TEXT,
    daily_verified_hours REAL DEFAULT 0.0
);

CREATE TABLE IF NOT EXISTS visits (
    visit_id TEXT PRIMARY KEY,
    member_id TEXT NOT NULL,
    caregiver_id TEXT,
    visit_type TEXT,
    visit_date TEXT,
    scheduled_time TEXT,
    scheduled_end_time TEXT,
    service_type TEXT,
    status TEXT,
    check_in_code TEXT,
    check_out_code TEXT,
    check_in_time TEXT,
    check_out_time TEXT,
    verified_hours REAL DEFAULT 0.0,
    visit_note TEXT,
    payroll_finalized INTEGER DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES members(member_id),
    FOREIGN KEY (caregiver_id) REFERENCES caregivers(caregiver_id)
);
