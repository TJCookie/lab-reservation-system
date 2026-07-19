-- Create Database
CREATE DATABASE IF NOT EXISTS lab_reservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_reservation;

-- 1. System User Table
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Primary Key',
    username VARCHAR(50) NOT NULL COMMENT 'Username',
    password VARCHAR(100) NOT NULL COMMENT 'Password (Encrypted)',
    role VARCHAR(20) NOT NULL COMMENT 'Role: ADMIN/TEACHER/STUDENT',
    status TINYINT NOT NULL DEFAULT 1 COMMENT 'Status: 1-Normal, 0-Disabled',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System User Table';

-- 2. Laboratory Information Table
CREATE TABLE IF NOT EXISTS lab_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Primary Key',
    lab_name VARCHAR(50) NOT NULL COMMENT 'Lab Name',
    location VARCHAR(100) COMMENT 'Location',
    status VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT 'Status: IDLE/RESERVED/USING/MAINTENANCE',
    capacity INT COMMENT 'Capacity',
    remark VARCHAR(200) COMMENT 'Remark',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Laboratory Information Table';

-- 3. Device Information Table
CREATE TABLE IF NOT EXISTS device_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Primary Key',
    device_name VARCHAR(50) NOT NULL COMMENT 'Device Name',
    lab_id BIGINT NOT NULL COMMENT 'Lab ID',
    status VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT 'Status',
    spec VARCHAR(100) COMMENT 'Specification',
    remark VARCHAR(200) COMMENT 'Remark',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    FOREIGN KEY (lab_id) REFERENCES lab_info(id),
    KEY idx_lab_status (lab_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Device Information Table';

-- 4. Course Information Table
CREATE TABLE IF NOT EXISTS course_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Primary Key',
    course_name VARCHAR(50) NOT NULL COMMENT 'Course Name',
    course_code VARCHAR(20) NOT NULL COMMENT 'Course Code',
    teacher_id BIGINT NOT NULL COMMENT 'Teacher ID',
    class_info VARCHAR(100) COMMENT 'Class Info',
    remark VARCHAR(200) COMMENT 'Remark',
    UNIQUE KEY uk_course_code (course_code),
    FOREIGN KEY (teacher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Course Information Table';

-- 5. Reservation Record Table
CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Primary Key',
    user_id BIGINT NOT NULL COMMENT 'User ID',
    resource_type VARCHAR(20) NOT NULL COMMENT 'Resource Type: LAB/DEVICE',
    resource_id BIGINT NOT NULL COMMENT 'Resource ID',
    reserve_type VARCHAR(20) NOT NULL COMMENT 'Reservation Type: SINGLE/MULTIPLE/COURSE',
    start_time DATETIME NOT NULL COMMENT 'Start Time',
    end_time DATETIME NOT NULL COMMENT 'End Time',
    course_id BIGINT COMMENT 'Course ID',
    repeat_rule VARCHAR(200) COMMENT 'Repeat Rule',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'Status: PENDING/APPROVED/CANCELED/EXPIRED/USING/FINISHED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Create Time',
    update_time DATETIME ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update Time',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    KEY idx_resource (resource_type, resource_id),
    KEY idx_time (start_time, end_time),
    KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Reservation Record Table';
