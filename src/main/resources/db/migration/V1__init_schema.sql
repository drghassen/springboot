create sequence if not exists users_seq start with 100 increment by 1;
create sequence if not exists notes_seq start with 100 increment by 1;
create sequence if not exists tasks_seq start with 100 increment by 1;
create sequence if not exists transactions_seq start with 100 increment by 1;

create table if not exists users (
    id bigint primary key,
    email varchar(255) not null unique,
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table if not exists notes (
    id bigint primary key,
    user_id bigint not null references users(id),
    title varchar(150) not null,
    content varchar(5000) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table if not exists tasks (
    id bigint primary key,
    user_id bigint not null references users(id),
    title varchar(150) not null,
    description varchar(2000),
    status varchar(20) not null,
    priority varchar(20) not null,
    due_date timestamp with time zone,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table if not exists transactions (
    id bigint primary key,
    user_id bigint not null references users(id),
    label varchar(150) not null,
    amount numeric(14, 2) not null,
    category varchar(30) not null,
    transaction_date timestamp with time zone not null,
    created_at timestamp with time zone not null
);

create index if not exists idx_notes_user_id on notes(user_id);
create index if not exists idx_tasks_user_id on tasks(user_id);
create index if not exists idx_tasks_user_status_priority on tasks(user_id, status, priority);
create index if not exists idx_transactions_user_id on transactions(user_id);
create index if not exists idx_transactions_user_category_date on transactions(user_id, category, transaction_date);
