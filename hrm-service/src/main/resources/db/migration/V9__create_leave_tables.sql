
-- 1. LEAVE TYPES


CREATE TABLE leave_types (
    id UUID PRIMARY KEY,

    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),

    default_days INTEGER NOT NULL,

    paid BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_leave_default_days
        CHECK (default_days >= 0)
);



-- 2. LEAVE BALANCES

CREATE TABLE leave_balances (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,
    leave_type_id UUID NOT NULL,

    year INTEGER NOT NULL,

    entitled_days DECIMAL(5,2) NOT NULL DEFAULT 0,
    used_days DECIMAL(5,2) NOT NULL DEFAULT 0,
    remaining_days DECIMAL(5,2) NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_leave_balance_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_leave_balance_type
        FOREIGN KEY (leave_type_id)
        REFERENCES leave_types(id),

    CONSTRAINT uq_employee_leave_balance
        UNIQUE (employee_id, leave_type_id, year),

    CONSTRAINT chk_leave_entitled_days
        CHECK (entitled_days >= 0),

    CONSTRAINT chk_leave_used_days
        CHECK (used_days >= 0),

    CONSTRAINT chk_leave_remaining_days
        CHECK (remaining_days >= 0)
);



-- 3. LEAVE REQUESTS

CREATE TABLE leave_requests (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,
    leave_type_id UUID NOT NULL,

    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    total_days DECIMAL(5,2) NOT NULL,

    reason VARCHAR(1000),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    approved_by UUID,
    approved_at TIMESTAMP,
    rejection_reason VARCHAR(1000),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_leave_request_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_leave_request_type
        FOREIGN KEY (leave_type_id)
        REFERENCES leave_types(id),

    CONSTRAINT chk_leave_request_dates
        CHECK (end_date >= start_date),

    CONSTRAINT chk_leave_request_days
        CHECK (total_days > 0),

    CONSTRAINT chk_leave_request_status
        CHECK (status IN (
            'PENDING',
            'APPROVED',
            'REJECTED',
            'CANCELLED'
        ))
);



--  4. INDEXES


CREATE INDEX idx_leave_balance_employee
    ON leave_balances(employee_id);

CREATE INDEX idx_leave_request_employee
    ON leave_requests(employee_id);

CREATE INDEX idx_leave_request_status
    ON leave_requests(status);

CREATE INDEX idx_leave_request_dates
    ON leave_requests(start_date, end_date);

CREATE INDEX idx_leave_request_type
    ON leave_requests(leave_type_id);