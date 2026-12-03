CREATE TABLE IF NOT EXISTS employees (

    -- Employee identity
    id UUID PRIMARY KEY,
    employee_code VARCHAR(30) NOT NULL UNIQUE,

    -- Personal information
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20),

    -- Employment information
    hire_date DATE NOT NULL,
    employment_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    employment_type VARCHAR(30) NOT NULL,

    -- Organizational assignment
    department_id UUID,
    position_id UUID,

    -- Audit information
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Business constraints
    CONSTRAINT chk_employee_status
        CHECK (
            employment_status IN (
                'ACTIVE',
                'ON_LEAVE',
                'SUSPENDED',
                'TERMINATED',
                'RESIGNED'
            )
        ),

    CONSTRAINT chk_employment_type
        CHECK (
            employment_type IN (
                'PERMANENT',
                'CONTRACT',
                'TEMPORARY',
                'INTERN'
            )
        )
);