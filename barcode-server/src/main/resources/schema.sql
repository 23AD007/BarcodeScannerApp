CREATE TABLE IF NOT EXISTS scan_log (
    scan_id VARCHAR(255) PRIMARY KEY,
    barcode_value VARCHAR(255) NOT NULL,
    device_id VARCHAR(255) NOT NULL,
    scanned_at TIMESTAMP NOT NULL,
    accepted BOOLEAN NOT NULL,
    reason VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS last_scan (
    barcode_value VARCHAR(255) PRIMARY KEY,
    last_scanned_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS employee (
    emp_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    barcode_value VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employee_month_status (
    emp_id BIGINT NOT NULL,
    active_month VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL,
    PRIMARY KEY (emp_id, active_month)
);
