create table co_speaker (
    id bigint generated always as identity primary key,
    submission_id bigint not null references submission (id) on delete cascade,
    speaker_id bigint not null references speaker (id),
    unique (submission_id, speaker_id)
);
