INSERT INTO users (username, email, password, enabled, account_non_locked, account_non_expired, credentials_non_expired, created_at, updated_at)
VALUES (
'admin',
'admin@test.com',
'$2a$10$Dow1zFZLhQZ8lqP/9QfZQeQ0XzK1B6kQkFhHh9P3Y8Kx2Wk5jR3eG',
true,true,true,true,
CURRENT_TIMESTAMP,
CURRENT_TIMESTAMP
);
--1234
-- Flight Schedule
INSERT INTO flight_schedules (
    flight_id,
    flight_number,
    eta,
    etd,
    monday,
    tuesday,
    wednesday,
    thursday,
    friday,
    saturday,
    sunday,
    start_operations_date,
    end_operations_date,
    routing,
    pax,
    equip,
    header_title,
    footer_title,
    created_at,
    updated_at
) VALUES (
    1,                          -- flight_id
    'DF101',                    -- flight_number
    '2026-03-02 10:00:00',      -- eta
    '2026-03-02 08:00:00',      -- etd
    TRUE,                       -- monday
    TRUE,                       -- tuesday
    TRUE,                       -- wednesday
    TRUE,                       -- thursday
    TRUE,                       -- friday
    FALSE,                      -- saturday
    FALSE,                      -- sunday
    '2026-03-01 00:00:00',      -- start_operations_date
    '2026-12-31 23:59:59',      -- end_operations_date
    'NYC-LAX',                  -- routing
    '180',                       -- pax
    'B737',                     -- equip
    'Morning Flight',           -- header_title
    'Evening Flight',           -- footer_title
    NOW(),                       -- created_at
    NOW()                        -- updated_at
);