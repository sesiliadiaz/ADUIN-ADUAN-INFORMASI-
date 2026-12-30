-- Base schema for a fresh ADUIN installation.
-- Import this file into aduin_db, then apply migrations in database/migrations.

CREATE TABLE categories (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE institutions (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    institution_name VARCHAR(150) NOT NULL,
    government_level VARCHAR(100) NOT NULL DEFAULT '',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Citizen', 'Officer', 'Admin') NOT NULL DEFAULT 'Citizen',
    institution_id INT UNSIGNED NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_email (email),
    KEY idx_users_institution_role (institution_id, role),
    CONSTRAINT fk_users_institution
        FOREIGN KEY (institution_id) REFERENCES institutions (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE complaints (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id INT UNSIGNED NOT NULL,
    institution_id INT UNSIGNED NOT NULL,
    category_id INT UNSIGNED NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(255) NOT NULL DEFAULT '',
    status ENUM(
        'MENUNGGU_VERIFIKASI',
        'DIVERIFIKASI',
        'DITOLAK',
        'MENUNGGU_TINDAK_LANJUT',
        'SEDANG_DIPROSES',
        'MENUNGGU_KONFIRMASI',
        'SELESAI'
    ) NOT NULL DEFAULT 'MENUNGGU_VERIFIKASI',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_complaints_user_created (user_id, created_at),
    KEY idx_complaints_institution_status (institution_id, status),
    KEY idx_complaints_category (category_id),
    KEY idx_complaints_status_created (status, created_at),
    CONSTRAINT fk_complaints_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_institution
        FOREIGN KEY (institution_id) REFERENCES institutions (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_complaints_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE evidences (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id INT UNSIGNED NOT NULL,
    file_url VARCHAR(255) NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_evidences_complaint_uploaded (complaint_id, uploaded_at),
    CONSTRAINT fk_evidences_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE follow_ups (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id INT UNSIGNED NOT NULL,
    officer_id INT UNSIGNED NOT NULL,
    description VARCHAR(2000) NOT NULL,
    deadline DATETIME NOT NULL,
    status VARCHAR(32) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_follow_ups_complaint (complaint_id, id),
    KEY idx_follow_ups_officer (officer_id),
    KEY idx_follow_ups_deadline_status (deadline, status),
    CONSTRAINT fk_follow_ups_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_follow_ups_officer
        FOREIGN KEY (officer_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE responses (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id INT UNSIGNED NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    message TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_responses_complaint_created (complaint_id, created_at),
    KEY idx_responses_user (user_id),
    CONSTRAINT fk_responses_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_responses_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE status_histories (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    complaint_id INT UNSIGNED NOT NULL,
    previous_status VARCHAR(32) NOT NULL,
    new_status VARCHAR(32) NOT NULL,
    changed_by INT UNSIGNED NOT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_histories_complaint_changed (complaint_id, changed_at, id),
    KEY idx_status_histories_changed_by (changed_by),
    KEY idx_status_histories_new_status_changed (new_status, changed_at),
    CONSTRAINT fk_status_histories_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_status_histories_user
        FOREIGN KEY (changed_by) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
