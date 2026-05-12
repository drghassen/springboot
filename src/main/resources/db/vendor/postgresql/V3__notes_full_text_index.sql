create index if not exists idx_notes_full_text
    on notes
    using gin (to_tsvector('simple', coalesce(title, '') || ' ' || coalesce(content, '')));
