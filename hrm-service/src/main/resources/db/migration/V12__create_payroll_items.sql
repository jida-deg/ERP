CREATE TABLE payroll_items (
    id UUID PRIMARY KEY,

    payroll_record_id UUID NOT NULL,
    salary_component_id UUID,

    component_name VARCHAR(100) NOT NULL,
    component_type VARCHAR(20) NOT NULL,
    calculation_type VARCHAR(20) NOT NULL,

    base_amount NUMERIC(12, 2),
    rate NUMERIC(8, 2),
    amount NUMERIC(12, 2) NOT NULL,

    taxable BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payroll_item_record
        FOREIGN KEY (payroll_record_id)
        REFERENCES payroll_records(id),

    CONSTRAINT fk_payroll_item_component
        FOREIGN KEY (salary_component_id)
        REFERENCES salary_components(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_payroll_item_type
        CHECK (component_type IN ('EARNING', 'DEDUCTION')),

    CONSTRAINT chk_payroll_item_calculation
        CHECK (calculation_type IN ('FIXED', 'PERCENTAGE')),

    CONSTRAINT chk_payroll_item_amount
        CHECK (amount >= 0)
);

CREATE INDEX idx_payroll_items_record
    ON payroll_items(payroll_record_id);

CREATE INDEX idx_payroll_items_component
    ON payroll_items(salary_component_id)