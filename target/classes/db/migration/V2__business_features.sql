create sequence if not exists note_history_seq start with 100 increment by 1;
create sequence if not exists monthly_budgets_seq start with 100 increment by 1;
create sequence if not exists recurring_transactions_seq start with 100 increment by 1;

alter table notes add column if not exists favorite boolean not null default false;
alter table notes add column if not exists archived boolean not null default false;

create table if not exists note_tags (
    note_id bigint not null references notes(id) on delete cascade,
    tag varchar(30) not null,
    primary key (note_id, tag)
);

create table if not exists note_history (
    id bigint primary key,
    note_id bigint not null,
    user_id bigint not null references users(id),
    action varchar(30) not null,
    title varchar(150) not null,
    content varchar(5000) not null,
    tags varchar(500),
    favorite boolean not null,
    archived boolean not null,
    changed_at timestamp with time zone not null
);

alter table tasks add column if not exists reminder_at timestamp with time zone;
alter table tasks add column if not exists recurrence_type varchar(20) not null default 'NONE';
alter table tasks add column if not exists recurrence_interval integer;
alter table tasks add column if not exists parent_task_id bigint references tasks(id);

create table if not exists monthly_budgets (
    id bigint primary key,
    user_id bigint not null references users(id),
    category varchar(30) not null,
    budget_month varchar(7) not null,
    planned_amount numeric(14, 2) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_monthly_budgets_user_category_month unique (user_id, category, budget_month)
);

create table if not exists recurring_transactions (
    id bigint primary key,
    user_id bigint not null references users(id),
    label varchar(150) not null,
    amount numeric(14, 2) not null,
    category varchar(30) not null,
    recurrence_type varchar(20) not null,
    next_run_date timestamp with time zone not null,
    active boolean not null default true,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create index if not exists idx_note_tags_tag on note_tags(tag);
create index if not exists idx_notes_user_archived_favorite on notes(user_id, archived, favorite);
create index if not exists idx_note_history_note_id on note_history(note_id);
create index if not exists idx_tasks_user_due_status on tasks(user_id, due_date, status);
create index if not exists idx_tasks_parent_task_id on tasks(parent_task_id);
create index if not exists idx_monthly_budgets_user_month on monthly_budgets(user_id, budget_month);
create index if not exists idx_recurring_transactions_user_active on recurring_transactions(user_id, active);
