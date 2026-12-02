CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    real_name VARCHAR(30) NOT NULL,
    student_no VARCHAR(20) UNIQUE,
    phone VARCHAR(20),
    email VARCHAR(80),
    status INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(30) NOT NULL UNIQUE,
    role_name VARCHAR(30) NOT NULL,
    remark VARCHAR(200),
    status INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT NULL,
    menu_name VARCHAR(40) NOT NULL,
    path VARCHAR(100) NULL,
    permission VARCHAR(80) NULL UNIQUE,
    menu_type CHAR(1) NOT NULL,
    sort_no INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_menu_parent FOREIGN KEY (parent_id) REFERENCES sys_menu(id)
);

CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id),
    CONSTRAINT fk_rm_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    CONSTRAINT fk_rm_menu FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS club (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(500),
    leader_id BIGINT NOT NULL,
    advisor_id BIGINT NOT NULL,
    status INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_club_leader FOREIGN KEY (leader_id) REFERENCES sys_user(id),
    CONSTRAINT fk_club_advisor FOREIGN KEY (advisor_id) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS club_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status INT NOT NULL DEFAULT 1,
    CONSTRAINT uk_club_member UNIQUE (club_id, user_id),
    CONSTRAINT fk_member_club FOREIGN KEY (club_id) REFERENCES club(id) ON DELETE CASCADE,
    CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS activity_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(200),
    status INT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS activity_application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_no VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(80) NOT NULL,
    club_id BIGINT NOT NULL,
    type_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    location VARCHAR(100) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    expected_people INT NOT NULL DEFAULT 0,
    budget DECIMAL(10, 2) NOT NULL DEFAULT 0,
    content VARCHAR(1000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    submitted_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_application_time CHECK (end_time > start_time),
    CONSTRAINT ck_application_people CHECK (expected_people >= 0),
    CONSTRAINT ck_application_budget CHECK (budget >= 0),
    CONSTRAINT fk_application_club FOREIGN KEY (club_id) REFERENCES club(id),
    CONSTRAINT fk_application_type FOREIGN KEY (type_id) REFERENCES activity_type(id),
    CONSTRAINT fk_application_user FOREIGN KEY (applicant_id) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS approval_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    stage VARCHAR(20) NOT NULL,
    decision VARCHAR(20) NOT NULL,
    comment VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_approval_stage UNIQUE (application_id, stage),
    CONSTRAINT fk_approval_application FOREIGN KEY (application_id) REFERENCES activity_application(id) ON DELETE CASCADE,
    CONSTRAINT fk_approval_user FOREIGN KEY (approver_id) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS activity_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL UNIQUE,
    activity_name VARCHAR(80) NOT NULL,
    actual_start_time TIMESTAMP NULL,
    actual_end_time TIMESTAMP NULL,
    summary VARCHAR(500),
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_application FOREIGN KEY (application_id) REFERENCES activity_application(id),
    CONSTRAINT fk_activity_user FOREIGN KEY (created_by) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(80) NOT NULL,
    content VARCHAR(1500) NOT NULL,
    publisher_id BIGINT NOT NULL,
    status INT NOT NULL DEFAULT 0,
    publish_time TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notice_user FOREIGN KEY (publisher_id) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS sys_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_name VARCHAR(120) NOT NULL,
    stored_name VARCHAR(120) NOT NULL UNIQUE,
    file_path VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type VARCHAR(100),
    business_type VARCHAR(30),
    business_id BIGINT,
    uploader_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_file_user FOREIGN KEY (uploader_id) REFERENCES sys_user(id)
);
