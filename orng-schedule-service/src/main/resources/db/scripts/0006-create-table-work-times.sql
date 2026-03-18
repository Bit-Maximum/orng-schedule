CREATE TABLE IF NOT EXISTS work_times
(
    id             BIGSERIAL PRIMARY KEY,
    employee_id    BIGINT      NOT NULL,
    office_id      BIGINT      NOT NULL,
    date_on        DATE        NOT NULL,
    worked_minutes INTEGER     NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,

    CONSTRAINT unique_one_day_in_office_for_employee
        UNIQUE (employee_id, date_on, office_id),

    CONSTRAINT chk_minutes_in_day
        CHECK (worked_minutes BETWEEN 0 AND 1440)

);

CREATE INDEX IF NOT EXISTS inx_day_in_office_for_employee
    ON work_times (employee_id, date_on, office_id);
