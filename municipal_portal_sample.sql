-- ============================================================================
-- Municipal Civic Issue & Complaint Redressal Portal
-- Deliverable: Database Schema & Sample Data Script
-- ============================================================================

CREATE DATABASE IF NOT EXISTS municipal_portal
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE municipal_portal;

-- ----------------------------------------------------------------------------
-- 1. Table Definitions
-- ----------------------------------------------------------------------------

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
    priority VARCHAR(20) NULL, -- Assigned exclusively by Ward Supervisor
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

-- ----------------------------------------------------------------------------
-- 2. Master Data (Wards & Issue Categories)
-- ----------------------------------------------------------------------------

INSERT IGNORE INTO wards (id, ward_code, zone_name) VALUES
(1, 'W-01', 'North Zone - Civil Lines'),
(2, 'W-02', 'South Zone - Dharampeth'),
(3, 'W-03', 'Central Zone - Sitabuldi'),
(4, 'W-04', 'East Zone - Wardhaman Nagar');

INSERT IGNORE INTO categories (id, category_name, default_sla_hours) VALUES
(1, 'Pothole & Road Damage', 48),
(2, 'Broken Streetlight', 24),
(3, 'Water Pipe Leakage', 12),
(4, 'Missed Waste Collection', 24),
(5, 'Blocked Drainage / Sewer', 36);

-- ----------------------------------------------------------------------------
-- 3. Sample Users (BCrypt Hashed Passwords)
-- ----------------------------------------------------------------------------

INSERT IGNORE INTO users (id, email, password_hash, full_name, phone, role, ward_id) VALUES
(1, 'system@local', '$2a$10$GaktyqPlKP3ZBc/TKYVaQ.cLTmwwqYXxHVOdNon0P1rQWbMEl5z8.', 'SLA Escalation System', '0000000000', 'SUPERVISOR', NULL),
(2, 'aryarahangdale25@gmail.com', '$2a$10$mhpKvtRgFH8ZfsfudKPpf.lHFzxt4dCsctQnwlZrm7YTB0Gk/.cne', 'Arya Kishorilal Rahangdale', '7620926275', 'CITIZEN', 1),
(3, 'avi@gmail.com', '$2a$10$qC3A440i6J78NqYDmaJjOOV.RP1fk6V4iI670eY9c1iJPJMn06AvS', 'Avi Sharma', '7620926276', 'ENGINEER', 1),
(4, 'priya@gmail.com', '$2a$10$8Kk2wTRgaXQ0yILd7Jbg40vij1Wc28VxZysgDdZewpDW0BKOtBZ7i', 'Priya Yadav', '7620926277', 'SUPERVISOR', 1),
(5, 'gauri@gmail.com', '$2a$10$qFrSQJ9/Xz9iBCr87nfdWub33g00KqNC/3vIlHBougt4sJ0Sz4oku', 'Gauri Jha', '7620926277', 'SUPERVISOR', 1);

-- ----------------------------------------------------------------------------
-- 4. Sample Complaints Covering Full Lifecycle
-- ----------------------------------------------------------------------------

-- Ticket 1: Newly submitted by Citizen (Priority is NULL until Supervisor reviews)
INSERT IGNORE INTO complaints (id, ticket_no, citizen_id, ward_id, category_id, engineer_id, landmark, description, status, priority, sla_deadline, created_at, escalated) VALUES
(1, 'TKT-2026-1001', 2, 1, 2, NULL, 'Near GPO Square, Civil Lines', 'Three consecutive streetlights are non-functional along the main footpath.', 'SUBMITTED', NULL, DATE_ADD(NOW(), INTERVAL 24 HOUR), NOW(), FALSE);

-- Ticket 2: Reviewed by Supervisor (Priority set to HIGH & assigned to Field Engineer)
INSERT IGNORE INTO complaints (id, ticket_no, citizen_id, ward_id, category_id, engineer_id, landmark, description, status, priority, sla_deadline, created_at, escalated) VALUES
(2, 'TKT-2026-1002', 2, 1, 1, 3, 'Main Square Market Road', 'Deep pothole near bus stop causing severe traffic congestion during peak hours.', 'ASSIGNED', 'HIGH', DATE_ADD(NOW(), INTERVAL 36 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), FALSE);

-- Ticket 3: Resolved by Engineer with Citizen Feedback
INSERT IGNORE INTO complaints (id, ticket_no, citizen_id, ward_id, category_id, engineer_id, landmark, description, status, priority, sla_deadline, created_at, resolved_at, escalated) VALUES
(3, 'TKT-2026-1003', 2, 2, 3, 3, 'Dharampeth Water Tank Crossroad', 'Clean water pipeline joint leaking continuously onto the service lane.', 'CLOSED', 'CRITICAL', DATE_ADD(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 18 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), FALSE);

-- ----------------------------------------------------------------------------
-- 5. Sample Audit Logs & Citizen Feedback
-- ----------------------------------------------------------------------------

INSERT IGNORE INTO complaint_audit_logs (id, complaint_id, changed_by_id, old_status, new_status, remarks, changed_at) VALUES
(1, 1, 2, NULL, 'SUBMITTED', 'Complaint submitted by citizen.', NOW()),
(2, 2, 2, NULL, 'SUBMITTED', 'Complaint submitted by citizen.', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(3, 2, 4, 'SUBMITTED', 'ASSIGNED', 'Assigned to Avi Sharma with Priority: HIGH | Remarks: Inspect immediately.', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(4, 3, 2, NULL, 'SUBMITTED', 'Complaint submitted by citizen.', DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(5, 3, 4, 'SUBMITTED', 'ASSIGNED', 'Assigned to Avi Sharma with Priority: CRITICAL', DATE_SUB(NOW(), INTERVAL 16 HOUR)),
(6, 3, 3, 'ASSIGNED', 'RESOLVED', 'Replaced damaged valve and sealed pipeline joint.', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(7, 3, 2, 'RESOLVED', 'CLOSED', 'Citizen confirmed satisfactory resolution.', DATE_SUB(NOW(), INTERVAL 1 HOUR));

INSERT IGNORE INTO citizen_feedback (id, complaint_id, decision, comments, submitted_at) VALUES
(1, 3, 'SATISFIED', 'Leakage was fixed promptly and road was cleaned after repair.', DATE_SUB(NOW(), INTERVAL 1 HOUR));
