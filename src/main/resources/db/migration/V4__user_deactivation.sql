alter table users add column if not exists active boolean not null default true;
alter table users add column if not exists deactivated_at timestamp with time zone;

create index if not exists idx_users_active on users(active);
