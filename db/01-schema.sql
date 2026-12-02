-- Hospital Management System schema (MySQL 8).
-- Loaded automatically by docker compose; can also be run by hand:
--   mysql -u root -p < db/01-schema.sql

CREATE DATABASE IF NOT EXISTS hospital CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital;

CREATE TABLE admins (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(60)     NOT NULL,
    email         VARCHAR(120),
    phone         VARCHAR(30),
    city          VARCHAR(60),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE doctors (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  CHAR(60)     NOT NULL,
    specialization VARCHAR(60)  NOT NULL,
    clinic_no      VARCHAR(20)  NOT NULL,
    phone          VARCHAR(30)  NOT NULL,
    email          VARCHAR(120) NOT NULL,
    gender         VARCHAR(10)  NOT NULL,
    dob            DATE         NOT NULL,
    blood          VARCHAR(3)   NOT NULL,
    city           VARCHAR(60)  NOT NULL,
    joining_date   DATE         NOT NULL,
    available      BOOLEAN      NOT NULL DEFAULT TRUE,
    address        VARCHAR(255),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_doctors_specialization (specialization, available)
);

CREATE TABLE receptionists (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(60)     NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    phone         VARCHAR(30)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    gender        VARCHAR(10)  NOT NULL,
    dob           DATE         NOT NULL,
    blood         VARCHAR(3)   NOT NULL,
    city          VARCHAR(60)  NOT NULL,
    joining_date  DATE         NOT NULL,
    address       VARCHAR(255),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE patients (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    name                  VARCHAR(100) NOT NULL,
    father_name           VARCHAR(100),
    username              VARCHAR(50)  NOT NULL UNIQUE,
    password_hash         CHAR(60)     NOT NULL,
    gender                VARCHAR(10)  NOT NULL,
    dob                   DATE         NOT NULL,
    blood                 VARCHAR(3)   NOT NULL,
    phone                 VARCHAR(30)  NOT NULL,
    email                 VARCHAR(120) NOT NULL,
    marital_status        VARCHAR(20)  NOT NULL,
    city                  VARCHAR(60)  NOT NULL,
    needed_specialization VARCHAR(60)  NOT NULL,
    address               VARCHAR(255),
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE appointments (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT          NOT NULL,
    doctor_id  INT          NOT NULL,
    app_date   DATE         NOT NULL,
    app_time   TIME         NOT NULL,
    reason     VARCHAR(255),
    status     ENUM ('Scheduled', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Scheduled',
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id) ON DELETE CASCADE,
    INDEX idx_appointments_slot (doctor_id, app_date, app_time),
    INDEX idx_appointments_patient (patient_id, app_date)
) AUTO_INCREMENT = 1001;
