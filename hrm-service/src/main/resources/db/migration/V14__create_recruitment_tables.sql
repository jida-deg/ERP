CREATE TABLE job_vacancies (
    id UUID PRIMARY KEY,

    vacancy_code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    department_id UUID NOT NULL,
    position_id UUID,

    employment_type VARCHAR(30) NOT NULL,
    location VARCHAR(150),

    number_of_positions INTEGER NOT NULL DEFAULT 1,

    minimum_salary NUMERIC(12,2),
    maximum_salary NUMERIC(12,2),
    currency VARCHAR(3) NOT NULL DEFAULT 'ETB',

    application_deadline DATE NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    created_by UUID NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_vacancy_positions
        CHECK (number_of_positions > 0),

    CONSTRAINT chk_vacancy_salary
        CHECK (
            minimum_salary IS NULL
            OR maximum_salary IS NULL
            OR maximum_salary >= minimum_salary
        ),

    CONSTRAINT chk_vacancy_status
        CHECK (status IN (
            'DRAFT',
            'PUBLISHED',
            'CLOSED',
            'CANCELLED',
            'FILLED'
        ))
);
CREATE TABLE candidates (
    id UUID PRIMARY KEY,

    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,

    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(30),

    address VARCHAR(255),

    resume_url VARCHAR(500),
    cover_letter TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE job_applications (
    id UUID PRIMARY KEY,

    candidate_id UUID NOT NULL,
    vacancy_id UUID NOT NULL,

    application_date DATE NOT NULL DEFAULT CURRENT_DATE,

    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',

    expected_salary NUMERIC(12,2),

    notes TEXT,

    reviewed_by UUID,
    reviewed_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_application_candidate
        FOREIGN KEY (candidate_id)
        REFERENCES candidates(id),

    CONSTRAINT fk_application_vacancy
        FOREIGN KEY (vacancy_id)
        REFERENCES job_vacancies(id),

    CONSTRAINT uq_candidate_vacancy
        UNIQUE (candidate_id, vacancy_id),

    CONSTRAINT chk_application_status
        CHECK (status IN (
            'SUBMITTED',
            'UNDER_REVIEW',
            'SHORTLISTED',
            'REJECTED',
            'HIRED',
            'WITHDRAWN'
        ))
);
CREATE TABLE interviews (
    id UUID PRIMARY KEY,

    application_id UUID NOT NULL,

    interview_date TIMESTAMP NOT NULL,

    interview_type VARCHAR(30) NOT NULL,

    location VARCHAR(255),

    interviewer_id UUID NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',

    score NUMERIC(5,2),

    feedback TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_interview_application
        FOREIGN KEY (application_id)
        REFERENCES job_applications(id),

    CONSTRAINT chk_interview_status
        CHECK (status IN (
            'SCHEDULED',
            'COMPLETED',
            'CANCELLED',
            'RESCHEDULED'
        )),

    CONSTRAINT chk_interview_score
        CHECK (score IS NULL OR (score >= 0 AND score <= 100))
);
CREATE INDEX idx_vacancy_status
    ON job_vacancies(status);

CREATE INDEX idx_vacancy_department
    ON job_vacancies(department_id);

CREATE INDEX idx_vacancy_deadline
    ON job_vacancies(application_deadline);

CREATE INDEX idx_application_candidate
    ON job_applications(candidate_id);

CREATE INDEX idx_application_vacancy
    ON job_applications(vacancy_id);

CREATE INDEX idx_application_status
    ON job_applications(status);

CREATE INDEX idx_interview_application
    ON interviews(application_id);

CREATE INDEX idx_interview_date
    ON interviews(interview_date);