-- ==========================
-- Table: contracts
-- ==========================
CREATE TABLE contracts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_name VARCHAR(255) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME
);

-- ==========================
-- Table: flights
-- ==========================
CREATE TABLE flights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_name VARCHAR(255),
    departure_time DATETIME,
    arrival_time DATETIME,
    base_price DECIMAL(10,2),
    arrived BOOLEAN,
    departed BOOLEAN,
    status VARCHAR(50),
    contract_id BIGINT,
    created_at DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME,
    FOREIGN KEY (contract_id) REFERENCES contracts(id)
);

-- ==========================
-- Table: additional_stuff
-- ==========================
CREATE TABLE additional_stuff (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    unit_of_charges VARCHAR(100),
    price_in_currency DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (contract_id) REFERENCES contracts(id)
);

-- ==========================
-- Table: additional_charges
-- ==========================
CREATE TABLE additional_charges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    unit_of_charges VARCHAR(100),
    price_in_currency DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (contract_id) REFERENCES contracts(id)
);

-- ==========================
-- Table: aircraft_rates
-- ==========================
CREATE TABLE aircraft_rates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_id BIGINT NOT NULL,
    aircraft_type VARCHAR(255),
    unit_of_measure VARCHAR(50),
    rate DECIMAL(12,2),
    aircraft_type_rate DECIMAL(12,2),
    cleaning_rate DECIMAL(12,2),
    FOREIGN KEY (contract_id) REFERENCES contracts(id)
);

-- ==========================
-- Table: services
-- ==========================
CREATE TABLE services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    default_price DECIMAL(18,2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME
);

-- ==========================
-- Table: flight_services
-- ==========================
CREATE TABLE flight_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT NOT NULL,
    service_id BIGINT,
    aircraft_rate_id BIGINT,
    additional_charge_id BIGINT,
    additional_stuff_id BIGINT,
    quantity INT NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    line_total DECIMAL(18,2) NOT NULL,
    description VARCHAR(500),
    source VARCHAR(255),
    type VARCHAR(50) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (flight_id) REFERENCES flights(id),
    FOREIGN KEY (service_id) REFERENCES services(id),
    FOREIGN KEY (aircraft_rate_id) REFERENCES aircraft_rates(id),
    FOREIGN KEY (additional_charge_id) REFERENCES additional_charges(id),
    FOREIGN KEY (additional_stuff_id) REFERENCES additional_stuff(id)
);

-- ==========================
-- Table: flight_daily_counts
-- ==========================
CREATE TABLE flight_daily_counts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT NOT NULL,
    service_id BIGINT,
    activity_date DATETIME NOT NULL,
    count DOUBLE DEFAULT 0.0,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (flight_id) REFERENCES flights(id),
    FOREIGN KEY (service_id) REFERENCES services(id)
);

-- ==========================
-- Table: flight_delays
-- ==========================
CREATE TABLE flight_delays (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_daily_count_id BIGINT,
    flight_id BIGINT,
    reason VARCHAR(255),
    recorded_at DATETIME,
    FOREIGN KEY (flight_daily_count_id) REFERENCES flight_daily_counts(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

-- ==========================
-- Table: flight_schedules
-- ==========================
CREATE TABLE flight_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT NOT NULL,
    flight_number VARCHAR(50),
    eta TIME,
    etd TIME,
    monday BOOLEAN,
    tuesday BOOLEAN,
    wednesday BOOLEAN,
    thursday BOOLEAN,
    friday BOOLEAN,
    saturday BOOLEAN,
    sunday BOOLEAN,
    start_operations_date DATETIME,
    end_operations_date DATETIME,
    routing VARCHAR(255),
    pax VARCHAR(50),
    equip VARCHAR(50),
    header_title VARCHAR(255),
    footer_title VARCHAR(255),
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

-- ==========================
-- Table: invoices
-- ==========================
CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(255) NOT NULL UNIQUE,
    issue_date DATE,
    status VARCHAR(50),
    total_amount DECIMAL(10,2) DEFAULT 0.0,
    created_at DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME
);

-- ==========================
-- Table: invoice_services
-- ==========================
CREATE TABLE invoice_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    flight_id BIGINT,
    invoice_date DATETIME NOT NULL,
    service_site VARCHAR(255),
    number_of_flights INT DEFAULT 1,
    fee DECIMAL(10,2),
    amount_owed DECIMAL(10,2),
    type VARCHAR(50) NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    deleted_at DATETIME,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

-- ==========================
-- Table: permissions
-- ==========================
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- ==========================
-- Table: roles
-- ==========================
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- ==========================
-- Table: role_permissions (many-to-many)
-- ==========================
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY(role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

-- ==========================
-- Table: users
-- ==========================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone_number VARCHAR(50),
    enabled BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    account_non_expired BOOLEAN DEFAULT TRUE,
    credentials_non_expired BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    updated_at DATETIME
);

-- ==========================
-- Table: user_roles (many-to-many)
-- ==========================
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY(user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);