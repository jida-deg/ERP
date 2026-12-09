
-- EMPLOYMENT CONTRACTS


CREATE TABLE employment_contracts (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,

    contract_number VARCHAR(50) NOT NULL UNIQUE,

    contract_type VARCHAR(30) NOT NULL,

    employment_type VARCHAR(30) NOT NULL,

    start_date DATE NOT NULL,

    end_date DATE,

    probation_start_date DATE,

    probation_end_date DATE,

    basic_salary NUMERIC(12, 2),

    currency VARCHAR(3) NOT NULL DEFAULT 'ETB',

    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    job_description TEXT,

    terms_and_conditions TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_employment_contract_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT chk_contract_dates
        CHECK (end_date IS NULL OR end_date >= start_date),

    CONSTRAINT chk_probation_dates
        CHECK (
            probation_end_date IS NULL
            OR probation_start_date IS NOT NULL
            AND probation_end_date >= probation_start_date
        ),

    CONSTRAINT chk_contract_salary
        CHECK (basic_salary IS NULL OR basic_salary >= 0),

    CONSTRAINT chk_contract_type
        CHECK (contract_type IN (
            'PERMANENT',
            'FIXED_TERM',
            'TEMPORARY',
            'INTERNSHIP'
        )),

    CONSTRAINT chk_employment_type
        CHECK (employment_type IN (
            'FULL_TIME',
            'PART_TIME',
            'CONTRACT',
            'INTERN'
        )),

    CONSTRAINT chk_contract_status
        CHECK (status IN (
            'DRAFT',
            'ACTIVE',
            'EXPIRED',
            'TERMINATED',
            'RENEWED'
        ))
);



-- EMPLOYMENT HISTORY

CREATE TABLE employment_history (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,

    contract_id UUID,

    change_type VARCHAR(40) NOT NULL,

    previous_value VARCHAR(255),

    new_value VARCHAR(255),

    effective_date DATE NOT NULL,

    reason TEXT,

    changed_by UUID,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_employment_history_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_employment_history_contract
        FOREIGN KEY (contract_id)
        REFERENCES employment_contracts(id),

    CONSTRAINT chk_employment_change_type
        CHECK (change_type IN (
            'HIRED',
            'PROMOTED',
            'TRANSFERRED',
            'SALARY_CHANGED',
            'CONTRACT_CREATED',
            'CONTRACT_RENEWED',
            'CONTRACT_TERMINATED',
            'STATUS_CHANGED'
        ))
);



-- INDEXES

CREATE INDEX idx_employment_contract_employee
    ON employment_contracts(employee_id);

CREATE INDEX idx_employment_contract_status
    ON employment_contracts(status);

CREATE INDEX idx_employment_contract_dates
    ON employment_contracts(start_date, end_date);

CREATE INDEX idx_employment_history_employee
    ON employment_history(employee_id);

CREATE INDEX idx_employment_history_contract
    ON employment_history(contract_id);

CREATE INDEX idx_employment_history_effective_date
    ON employment_history(effective_date);

CREATE INDEX idx_employment_history_change_type
    ON employment_history(change_type);