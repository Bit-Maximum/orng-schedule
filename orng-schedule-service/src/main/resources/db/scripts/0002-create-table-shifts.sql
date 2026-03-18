create table if not exists shifts
(
    id           bigserial primary key,
    office_id    bigint      not null,
    employee_id  bigint      not null,
    scheduled_on date        not null,
    start_at     time        not null,
    end_at       time        not null,
    is_deleted   boolean     not null default false,
    created_at   timestamptz not null default now(),
    updated_at   timestamptz not null default now(),

    constraint shifts_time_chk
        check (start_at < end_at)
);

-- одна активная смена сотрудника в ДЕНЬ в РАМКАХ ОДНОГО офиса
create unique index if not exists uq_shifts_employee_office_day_active
    on shifts (scheduled_on, employee_id, office_id)
    where is_deleted = false;
