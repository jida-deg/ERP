ALTER TABLE positions
    ADD COLUMN department_id UUID;

ALTER TABLE positions
    ADD CONSTRAINT fk_position_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id);

CREATE INDEX idx_positions_department
    ON positions(department_id);
