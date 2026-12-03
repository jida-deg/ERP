ALTER TABLE employees
    DROP CONSTRAINT chk_employee_status;

ALTER TABLE employees
    ADD CONSTRAINT chk_employee_status
        CHECK (
            employment_status IN (
                'ACTIVE',
                'ON_LEAVE',
                'SUSPENDED',
                'TERMINATED',
                'INACTIVE',
                'RESIGNED'
            )
        );
