CREATE TABLE departments (
    id UUID PRIMARY KEY,
    department_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    parent_department_id UUID,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_department_parent
        FOREIGN KEY (parent_department_id)
        REFERENCES departments(id),

    CONSTRAINT chk_department_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_departments_code
    ON departments(department_code);

CREATE INDEX idx_departments_name
    ON departments(name);

CREATE INDEX idx_departments_parent
    ON departments(parent_department_id);