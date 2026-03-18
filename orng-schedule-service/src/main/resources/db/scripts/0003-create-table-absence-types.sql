create table if not exists absence_types
(
    id   bigserial primary key,
    code varchar(255) not null,
    name varchar(255) not null,

    constraint uq_absence_types_code unique (code),
    constraint chk_absence_types_code_not_empty check (code <> ''),
    constraint chk_absence_types_name_not_empty check (name <> '')
);
