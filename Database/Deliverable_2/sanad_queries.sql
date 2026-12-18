-- Query 1 (aggregate, joins 3 tables)
-- For each caregiver, reports completed visits, family ratings, and total payroll.
-- Equal payroll entries are summed individually; the LEFT JOINs keep caregivers with no matching visits or payroll.
WITH VisitAgg AS (
    SELECT
        caregiver_id,
        COUNT(*) AS completed_visits,
        CAST(AVG(CAST(family_rating AS DECIMAL(3,2))) AS DECIMAL(3,2)) AS avg_family_rating
    FROM VISIT
    WHERE visit_status = 'Completed'
    GROUP BY caregiver_id
),
PayrollAgg AS (
    SELECT
        caregiver_id,
        SUM(amount_paid) AS total_payroll_paid
    FROM PAYROLL
    GROUP BY caregiver_id
)
SELECT
    c.caregiver_id,
    c.full_name AS caregiver_name,
    c.district,
    COALESCE(va.completed_visits, 0) AS completed_visits,
    va.avg_family_rating,
    COALESCE(pa.total_payroll_paid, 0) AS total_payroll_paid
FROM CAREGIVER AS c
LEFT JOIN VisitAgg AS va
    ON c.caregiver_id = va.caregiver_id
LEFT JOIN PayrollAgg AS pa
    ON c.caregiver_id = pa.caregiver_id
ORDER BY avg_family_rating DESC, completed_visits DESC;

-- Query 2 (district aggregate, joins 3 tables)
-- Compares hub battery averages with alert counts by district.
-- Alerts are grouped per member first; every member with a hub is included, regardless of monitoring_status.
WITH AlertAgg AS (
    SELECT
        member_id,
        COUNT(*) AS total_alerts,
        MAX(escalation_level) AS max_escalation_tier,
        SUM(CASE WHEN alert_status IN ('Open', 'Escalated') THEN 1 ELSE 0 END) AS active_alerts
    FROM ALERT
    GROUP BY member_id
)
SELECT
    m.district,
    COUNT(DISTINCT m.member_id) AS monitored_members,
    AVG(CAST(h.battery_status AS DECIMAL(5,2))) AS avg_hub_battery_pct,
    COALESCE(SUM(aa.total_alerts), 0) AS total_alerts,
    MAX(aa.max_escalation_tier) AS max_escalation_tier,
    COALESCE(SUM(aa.active_alerts), 0) AS active_alerts
FROM MEMBER AS m
INNER JOIN HOME_HUB AS h
    ON m.member_id = h.member_id
LEFT JOIN AlertAgg AS aa
    ON m.member_id = aa.member_id
GROUP BY m.district
ORDER BY active_alerts DESC, total_alerts DESC;

-- Query 3 (subquery with 3 tables)
-- Lists active subscriptions priced above the average active fee, with the paying contact.
SELECT
    m.member_id,
    m.full_name AS member_name,
    m.district,
    s.plan_type,
    s.monthly_fee,
    fc.full_name AS paying_contact,
    fc.phone_number AS contact_phone
FROM MEMBER AS m
INNER JOIN SUBSCRIPTION AS s
    ON m.member_id = s.member_id
INNER JOIN FAMILY_CONTACT AS fc
    ON s.contact_id = fc.contact_id
WHERE s.subscription_status = 'Active'
  AND s.monthly_fee > (
      SELECT AVG(monthly_fee)
      FROM SUBSCRIPTION
      WHERE subscription_status = 'Active'
  )
ORDER BY s.monthly_fee DESC;

-- Query 4 (correlated NOT EXISTS subquery)
-- Finds Available caregivers with fewer than 10 hours of work per day and a current background check.
-- It excludes caregivers assigned open or escalated alerts.
SELECT
    c.caregiver_id,
    c.full_name,
    c.district,
    c.daily_working_hours,
    c.bg_check_expiry_date
FROM CAREGIVER AS c
WHERE c.availability_status = 'Available'
  AND c.daily_working_hours < 10
  AND c.bg_check_expiry_date >= CAST(GETDATE() AS DATE)
  AND NOT EXISTS (
      SELECT 1
      FROM ALERT AS a
      WHERE a.caregiver_id = c.caregiver_id
        AND a.alert_status IN ('Open', 'Escalated')
  )
ORDER BY c.daily_working_hours ASC;

-- Query 5 (joins 5 tables)
-- Traces sensor-linked alerts to the member, event, sensor, and hub.
-- The INNER JOIN to SENSOR_EVENT leaves out alerts without an event_id.
SELECT
    a.alert_id,
    m.full_name AS member_name,
    m.district,
    h.power_status AS hub_power,
    s.serial_number AS sensor_serial,
    s.room AS sensor_room,
    se.event_type,
    se.event_timestamp,
    a.alert_type,
    a.escalation_level,
    a.alert_status,
    a.service_number
FROM ALERT AS a
INNER JOIN MEMBER AS m
    ON a.member_id = m.member_id
INNER JOIN SENSOR_EVENT AS se
    ON a.event_id = se.event_id
INNER JOIN SENSOR AS s
    ON se.sensor_id = s.sensor_id
INNER JOIN HOME_HUB AS h
    ON s.hub_id = h.hub_id
ORDER BY se.event_timestamp DESC;

-- Query 6 (joins 5 tables)
-- Lists unpaid and overdue invoices with the member's call_order = 1 contact.
-- This contact may differ from the one recorded on SUBSCRIPTION.
SELECT
    i.invoice_id,
    i.issue_date,
    i.total_amount,
    i.payment_status,
    s.plan_type,
    m.full_name AS member_name,
    fc.full_name AS primary_contact,
    fc.phone_number,
    fc.email,
    fc.time_zone
FROM INVOICE AS i
INNER JOIN SUBSCRIPTION AS s
    ON i.subscription_id = s.subscription_id
INNER JOIN MEMBER AS m
    ON s.member_id = m.member_id
INNER JOIN HAS_CONTACT AS hc
    ON m.member_id = hc.member_id
    AND hc.call_order = 1
INNER JOIN FAMILY_CONTACT AS fc
    ON hc.contact_id = fc.contact_id
WHERE i.payment_status IN ('Unpaid', 'Overdue')
ORDER BY i.issue_date ASC;

-- Query 7 (aggregate with 3 tables)
-- Counts voice messages and alerts separately, so multiple alerts do not inflate the played message count.
-- A member appears only if they have at least one message or one alert.
WITH MessageAgg AS (
    SELECT
        member_id,
        COUNT(*) AS total_voice_messages,
        SUM(CASE WHEN delivery_status = 'Played' THEN 1 ELSE 0 END) AS messages_played
    FROM AUDIO_MESSAGE
    GROUP BY member_id
),
AlertAgg AS (
    SELECT
        member_id,
        COUNT(*) AS total_alerts
    FROM ALERT
    GROUP BY member_id
)
SELECT
    m.member_id,
    m.full_name AS member_name,
    COALESCE(ma.total_voice_messages, 0) AS total_voice_messages,
    COALESCE(ma.messages_played, 0) AS messages_played,
    COALESCE(aa.total_alerts, 0) AS total_alerts
FROM MEMBER AS m
LEFT JOIN MessageAgg AS ma
    ON m.member_id = ma.member_id
LEFT JOIN AlertAgg AS aa
    ON m.member_id = aa.member_id
WHERE COALESCE(ma.total_voice_messages, 0) > 0
   OR COALESCE(aa.total_alerts, 0) > 0
ORDER BY total_alerts DESC, total_voice_messages DESC;

-- Query 8 (subqueries across 3 relations)
-- For members with consent history, shows their latest consent and the latest Daily report, if one exists.
-- It does not restrict consent_status to Active.
SELECT
    m.member_id,
    m.full_name AS member_name,
    c.consent_status,
    c.expiry_date AS consent_expiry,
    DATEDIFF(DAY, CAST(GETDATE() AS DATE), c.expiry_date) AS days_until_expiry,
    wr.safety_status AS daily_safety_flag,
    wr.sleep_status,
    wr.meal_status,
    wr.activity_trend
FROM MEMBER AS m
INNER JOIN (
    SELECT
        member_id,
        consent_status,
        expiry_date,
        ROW_NUMBER() OVER (
            PARTITION BY member_id
            ORDER BY consent_date DESC
        ) AS rn
    FROM CONSENT
) AS c
    ON m.member_id = c.member_id
    AND c.rn = 1
LEFT JOIN (
    SELECT
        member_id,
        safety_status,
        sleep_status,
        meal_status,
        activity_trend,
        ROW_NUMBER() OVER (
            PARTITION BY member_id
            ORDER BY report_date DESC
        ) AS rn
    FROM WELLBEING_REPORT
    WHERE report_type = 'Daily'
) AS wr
    ON m.member_id = wr.member_id
    AND wr.rn = 1
ORDER BY days_until_expiry ASC;

