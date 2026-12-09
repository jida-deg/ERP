CREATE TABLE attendance (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,

    attendance_date DATE NOT NULL,

    check_in TIMESTAMP,
    check_out TIMESTAMP,

    working_hours DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    overtime_hours DECIMAL(5, 2) NOT NULL DEFAULT 0.00,

    status VARCHAR(20) NOT NULL DEFAULT 'PRESENT',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_attendance_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT uq_employee_attendance_date
        UNIQUE (employee_id, attendance_date),

    CONSTRAINT chk_attendance_status
        CHECK (status IN (
            'PRESENT',
            'LATE',
            'ABSENT',
            'HALF_DAY',
            'ON_LEAVE'
        )),

    CONSTRAINT chk_attendance_working_hours
        CHECK (working_hours >= 0),

    CONSTRAINT chk_attendance_overtime_hours
        CHECK (overtime_hours >= 0),

    CONSTRAINT chk_attendance_checkout
        CHECK (
            check_out IS NULL
            OR check_in IS NOT NULL
            AND check_out > check_in
        )
);

CREATE INDEX idx_attendance_employee
    ON attendance(employee_id);

CREATE INDEX idx_attendance_date
    ON attendance(attendance_date);

CREATE INDEX idx_attendance_status
    ON attendance(status);