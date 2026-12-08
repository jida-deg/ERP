CREATE TABLE employee_salary_assignments (
    id UUID PRIMARY KEY,

    employee_id UUID NOT NULL,
    salary_structure_id UUID NOT NULL,

    effective_from DATE NOT NULL,
    effective_to DATE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    assigned_by UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_salary_assignment_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_salary_assignment_structure
        FOREIGN KEY (salary_structure_id)
        REFERENCES salary_structures(id),

    CONSTRAINT chk_salary_assignment_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_salary_assignment_dates
        CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX idx_salary_assignment_employee
    ON employee_salary_assignments(employee_id);

CREATE INDEX idx_salary_assignment_structure
    ON employee_salary_assignments(salary_structure_id);

CREATE INDEX idx_salary_assignment_effective_dates
    ON employee_salary_assignments(effective_from, effective_to);