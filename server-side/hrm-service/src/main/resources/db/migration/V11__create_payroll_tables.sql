-- ==========================================
-- 1. Salary Structures
-- ==========================================

CREATE TABLE salary_structures (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    currency VARCHAR(3) NOT NULL DEFAULT 'ETB',
    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- 2. Salary Components
-- ==========================================

CREATE TABLE salary_components (
    id UUID PRIMARY KEY,
    salary_structure_id UUID NOT NULL,

    component_name VARCHAR(100) NOT NULL,
    component_type VARCHAR(20) NOT NULL,
    calculation_type VARCHAR(20) NOT NULL,

    amount NUMERIC(12, 2),
    percentage NUMERIC(5, 2),

    taxable BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_salary_component_structure
        FOREIGN KEY (salary_structure_id)
        REFERENCES salary_structures(id),

    CONSTRAINT chk_component_type
        CHECK (component_type IN ('EARNING', 'DEDUCTION')),

    CONSTRAINT chk_calculation_type
        CHECK (calculation_type IN ('FIXED', 'PERCENTAGE')),

    CONSTRAINT chk_component_amount
        CHECK (amount IS NULL OR amount >= 0),

    CONSTRAINT chk_component_percentage
        CHECK (percentage IS NULL OR percentage >= 0)
);


-- ==========================================
-- 3. Payroll Periods
-- ==========================================

CREATE TABLE payroll_periods (
    id UUID PRIMARY KEY,

    period_name VARCHAR(100) NOT NULL UNIQUE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',

    processed_at TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by UUID,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_payroll_period_dates
        CHECK (end_date >= start_date),

    CONSTRAINT chk_payroll_period_status
        CHECK (
            status IN (
                'OPEN',
                'PROCESSING',
                'PROCESSED',
                'APPROVED',
                'CLOSED'
            )
        )
);


-- ==========================================
-- 4. Payroll Records
-- ==========================================

CREATE TABLE payroll_records (
    id UUID PRIMARY KEY,

    payroll_period_id UUID NOT NULL,
    employee_id UUID NOT NULL,

    basic_salary NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_earnings NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_deductions NUMERIC(12, 2) NOT NULL DEFAULT 0,
    net_salary NUMERIC(12, 2) NOT NULL DEFAULT 0,

    currency VARCHAR(3) NOT NULL DEFAULT 'ETB',

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    processed_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payroll_record_period
        FOREIGN KEY (payroll_period_id)
        REFERENCES payroll_periods(id),

    CONSTRAINT fk_payroll_record_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT uq_employee_payroll_period
        UNIQUE (payroll_period_id, employee_id),

    CONSTRAINT chk_payroll_amounts
        CHECK (
            basic_salary >= 0
            AND total_earnings >= 0
            AND total_deductions >= 0
            AND net_salary >= 0
        ),

    CONSTRAINT chk_payroll_record_status
        CHECK (
            status IN (
                'DRAFT',
                'PROCESSED',
                'APPROVED',
                'CANCELLED'
            )
        )
);


-- ==========================================
-- Indexes
-- ==========================================

CREATE INDEX idx_salary_component_structure
    ON salary_components(salary_structure_id);

CREATE INDEX idx_payroll_period_dates
    ON payroll_periods(start_date, end_date);

CREATE INDEX idx_payroll_period_status
    ON payroll_periods(status);

CREATE INDEX idx_payroll_record_employee
    ON payroll_records(employee_id);

CREATE INDEX idx_payroll_record_period
    ON payroll_records(payroll_period_id);

CREATE INDEX idx_payroll_record_status
    ON payroll_records(status);