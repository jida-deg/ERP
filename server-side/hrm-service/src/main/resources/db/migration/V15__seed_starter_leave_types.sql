INSERT INTO leave_types (
    id,
    code,
    name,
    description,
    default_days,
    paid,
    active
)
VALUES
    (
        'f2a3471c-6e4b-4d82-9a0a-1e4c92f8b301',
        'ANNUAL',
        'Annual Leave',
        'Starter category. Set your organization policy before use.',
        0,
        FALSE,
        TRUE
    ),
    (
        'f2a3471c-6e4b-4d82-9a0a-1e4c92f8b302',
        'SICK',
        'Sick Leave',
        'Starter category. Set your organization policy before use.',
        0,
        FALSE,
        TRUE
    ),
    (
        'f2a3471c-6e4b-4d82-9a0a-1e4c92f8b303',
        'PERSONAL',
        'Personal Leave',
        'Starter category. Set your organization policy before use.',
        0,
        FALSE,
        TRUE
    )
ON CONFLICT (code) DO NOTHING;
