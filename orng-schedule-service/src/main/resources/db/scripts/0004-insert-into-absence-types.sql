insert into absence_types (code, name)
values ('vacation', 'Отпуск'),
       ('sick', 'Больничный')
on conflict (code) do nothing;