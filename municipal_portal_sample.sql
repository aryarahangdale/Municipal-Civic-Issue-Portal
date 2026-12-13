
-- Municipal Civic Issue & Complaint Redressal Portal
-- Schema & Sample Data Script

CREATE DATABASE IF NOT EXISTS municipal_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE municipal_portal;

CREATE TABLE IF NOT EXISTS wards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ward_code VARCHAR(20) NOT NULL UNIQUE,
    zone_name VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    default_sla_hours INT NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(30) NOT NULL,
    ward_id BIGINT,
    CONSTRAINT fk_user_ward FOREIGN KEY (ward_id) REFERENCES wards(id)
);

CREATE TABLE IF NOT EXISTS complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_no VARCHAR(40) NOT NULL UNIQUE,
    citizen_id BIGINT NOT NULL,
    ward_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    engineer_id BIGINT,
    landmark VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    initial_photo_path VARCHAR(255),
    status VARCHAR(40) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    sla_deadline DATETIME,
    created_at DATETIME NOT NULL,
    resolved_at DATETIME,
    escalated BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_complaint_citizen FOREIGN KEY (citizen_id) REFERENCES users(id),
    CONSTRAINT fk_complaint_ward FOREIGN KEY (ward_id) REFERENCES wards(id),
    CONSTRAINT fk_complaint_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_complaint_engineer FOREIGN KEY (engineer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS complaint_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT NOT NULL,
    changed_by_id BIGINT NOT NULL,
    old_status VARCHAR(40),
    new_status VARCHAR(40),
    remarks VARCHAR(1000),
    proof_image_path VARCHAR(255),
    changed_at DATETIME NOT NULL,
    CONSTRAINT fk_log_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id),
    CONSTRAINT fk_log_user FOREIGN KEY (changed_by_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS citizen_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT NOT NULL UNIQUE,
    decision VARCHAR(30) NOT NULL,
    comments VARCHAR(1000),
    submitted_at DATETIME NOT NULL,
    CONSTRAINT fk_feedback_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id)
);

-- Sample Master Data
INSERT IGNORE INTO wards (id, ward_code, zone_name) VALUES
(1, 'W-01', 'North Zone'),
(2, 'W-02', 'South Zone'),
(3, 'W-03', 'Central Zone');

INSERT IGNORE INTO categories (id, category_name, default_sla_hours) VALUES
(1, 'Pothole & Road Damage', 48),
(2, 'Broken Streetlight', 24),
(3, 'Water Pipe Leakage', 12),
(4, 'Missed Waste Collection', 24);

-- Sample Users (Password for all accounts: pass@123)
INSERT IGNORE INTO users (id, email, password_hash, full_name, phone, role, ward_id) VALUES
(1, 'citizen@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Citizen Demo', '9876543210', 'CITIZEN', NULL),
(2, 'supervisor@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Ward Supervisor', '9876543211', 'SUPERVISOR', 1),
(3, 'engineer@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Field Engineer', '9876543212', 'ENGINEER', 1),
(4, 'system@local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System SLA Bot', '0000000000', 'SUPERVISOR', NULL);

-- Sample Ticket
INSERT IGNORE INTO complaints (id, ticket_no, citizen_id, ward_id, category_id, engineer_id, landmark, description, status, priority, sla_deadline, created_at, escalated) VALUES
(1, 'TKT-2026-DEMO01', 1, 1, 1, 3, 'Main Square Market Road', 'Large pothole causing traffic congestion near bus stop.', 'ASSIGNED', 'HIGH', DATE_ADD(NOW(), INTERVAL 24 HOUR), NOW(), FALSE);
