-- ScholarshipSync database schema
-- MySQL 8.0+ / XAMPP. Import this file in phpMyAdmin.
CREATE DATABASE IF NOT EXISTS scholarshipsync CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE scholarshipsync;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS scholarship_import_logs;
DROP TABLE IF EXISTS application_status_history;
DROP TABLE IF EXISTS approved_scholarships;
DROP TABLE IF EXISTS interviews;
DROP TABLE IF EXISTS submitted_documents;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS advertisements;
DROP TABLE IF EXISTS eligibility_required_documents;
DROP TABLE IF EXISTS eligibility_criteria;
DROP TABLE IF EXISTS scholarships;
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id VARCHAR(32) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT','ADMIN','COMMITTEE','MARKETING') NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email),
    KEY idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE students (
    user_id VARCHAR(32) NOT NULL,
    academic_program VARCHAR(100) NOT NULL,
    current_cgpa DECIMAL(3,2) NULL,
    family_income DECIMAL(12,2) NULL,
    scholarship_status ENUM('NONE','APPROVED') NOT NULL DEFAULT 'NONE',
    PRIMARY KEY (user_id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE staff (
    user_id VARCHAR(32) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_staff_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE scholarships (
    scholarship_id VARCHAR(20) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    category ENUM('Need-Based','Merit-Based') NOT NULL,
    academic_program VARCHAR(100) NOT NULL,
    amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    seats INT UNSIGNED NOT NULL DEFAULT 1,
    application_deadline DATE NULL,
    source_portal VARCHAR(80) NULL,
    created_by VARCHAR(32) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (scholarship_id),
    UNIQUE KEY uq_scholarships_title (title),
    KEY idx_scholarships_program (academic_program),
    KEY idx_scholarships_deadline (application_deadline),
    CONSTRAINT fk_scholarships_creator FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE eligibility_criteria (
    criteria_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    scholarship_id VARCHAR(20) NOT NULL,
    is_defined BOOLEAN NOT NULL DEFAULT FALSE,
    min_cgpa DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    max_family_income DECIMAL(12,2) NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (criteria_id),
    UNIQUE KEY uq_criteria_scholarship (scholarship_id),
    CONSTRAINT fk_criteria_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE eligibility_required_documents (
    criteria_id BIGINT UNSIGNED NOT NULL,
    document_type VARCHAR(80) NOT NULL,
    PRIMARY KEY (criteria_id, document_type),
    CONSTRAINT fk_required_docs_criteria FOREIGN KEY (criteria_id) REFERENCES eligibility_criteria(criteria_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE advertisements (
    advertisement_id VARCHAR(20) NOT NULL,
    scholarship_id VARCHAR(20) NOT NULL,
    advertisement_text TEXT NOT NULL,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(32) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at DATETIME NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (advertisement_id),
    UNIQUE KEY uq_advertisement_scholarship (scholarship_id),
    KEY idx_advertisements_published (is_published),
    CONSTRAINT fk_advertisements_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_advertisements_creator FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE applications (
    application_id VARCHAR(20) NOT NULL,
    student_id VARCHAR(32) NOT NULL,
    scholarship_id VARCHAR(20) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    personal_statement TEXT NOT NULL,
    cgpa_at_application DECIMAL(3,2) NOT NULL,
    family_income_at_application DECIMAL(12,2) NOT NULL,
    submitted_date DATE NOT NULL,
    status ENUM('PENDING','SHORTLISTED','INTERVIEW','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    remarks TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (application_id),
    UNIQUE KEY uq_application_student_scholarship (student_id, scholarship_id),
    KEY idx_applications_status (status),
    KEY idx_applications_student (student_id),
    KEY idx_applications_scholarship (scholarship_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_applications_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE submitted_documents (
    document_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    application_id VARCHAR(20) NOT NULL,
    document_type VARCHAR(80) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NULL,
    verification_status ENUM('Pending','Verified','Invalid') NOT NULL DEFAULT 'Pending',
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (document_id),
    UNIQUE KEY uq_application_document_type (application_id, document_type),
    CONSTRAINT fk_documents_application FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE interviews (
    interview_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    application_id VARCHAR(20) NOT NULL,
    interview_date DATE NOT NULL,
    interview_time TIME NOT NULL,
    interview_mode VARCHAR(40) NOT NULL,
    venue VARCHAR(255) NOT NULL,
    scheduled_by VARCHAR(32) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (interview_id),
    UNIQUE KEY uq_interview_application (application_id),
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_interviews_staff FOREIGN KEY (scheduled_by) REFERENCES staff(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE approved_scholarships (
    approval_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    application_id VARCHAR(20) NOT NULL,
    student_id VARCHAR(32) NOT NULL,
    scholarship_id VARCHAR(20) NOT NULL,
    approval_date DATE NOT NULL,
    approved_by VARCHAR(32) NULL,
    PRIMARY KEY (approval_id),
    UNIQUE KEY uq_approved_student (student_id),
    UNIQUE KEY uq_approved_application (application_id),
    CONSTRAINT fk_approved_application FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_approved_student FOREIGN KEY (student_id) REFERENCES students(user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_approved_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_approved_staff FOREIGN KEY (approved_by) REFERENCES staff(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE application_status_history (
    history_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    application_id VARCHAR(20) NOT NULL,
    old_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    changed_by VARCHAR(32) NULL,
    remarks TEXT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (history_id),
    KEY idx_status_history_application (application_id, changed_at),
    CONSTRAINT fk_status_history_application FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_status_history_user FOREIGN KEY (changed_by) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE scholarship_import_logs (
    import_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    portal_name VARCHAR(80) NOT NULL,
    imported_by VARCHAR(32) NULL,
    total_received INT UNSIGNED NOT NULL DEFAULT 0,
    added_count INT UNSIGNED NOT NULL DEFAULT 0,
    updated_count INT UNSIGNED NOT NULL DEFAULT 0,
    skipped_count INT UNSIGNED NOT NULL DEFAULT 0,
    import_status ENUM('SUCCESS','FAILED','PARTIAL') NOT NULL,
    message TEXT NULL,
    imported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (import_id),
    CONSTRAINT fk_import_logs_user FOREIGN KEY (imported_by) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;
