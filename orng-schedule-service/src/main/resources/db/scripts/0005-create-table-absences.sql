create table if not exists absences
(
    id              bigserial primary key,
    employee_id     bigint      not null,
    absence_type_id bigint      not null,
    absent_on       date        not null,
    is_deleted      boolean     not null default false,
    created_at      timestamptz not null default now(),
    updated_at      timestamptz not null default now(),

    constraint fk_absences_absence_type
        foreign key (absence_type_id)
            references absence_types (id)
            on delete restrict
);

-- одно активное отсутствие сотрудника в день
create unique index if not exists uq_absences_employee_day_active
    on absences (employee_id, absent_on)
    where is_deleted = false;
