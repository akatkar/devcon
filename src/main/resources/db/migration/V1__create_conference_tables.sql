create table conference (
                            id            bigint generated always as identity primary key,
                            name          text        not null,
                            city          text        not null,
                            venue         text        not null,
                            time_zone     text        not null,
                            starts_on     date        not null,
                            ends_on       date        not null,
                            cfp_opens_at  timestamptz not null,
                            cfp_closes_at timestamptz not null
);

create table speaker (
                         id              bigint generated always as identity primary key,
                         name            text not null,
                         email           text not null unique,
                         job_title       text,
                         company         text,
                         bio             text,
                         github_username text unique,
                         avatar_url      text
);

create table submission (
                            id            bigint generated always as identity primary key,
                            conference_id bigint      not null references conference (id),
                            speaker_id    bigint      not null references speaker (id),
                            title         text        not null,
                            description   text        not null,
                            level         text        not null,
                            format        text        not null,
                            track         text        not null,
                            status        text        not null,
                            submitted_at  timestamptz not null
);

create table session (
                         id            bigint generated always as identity primary key,
                         conference_id bigint      not null references conference (id),
                         submission_id bigint      not null unique references submission (id),
                         room          text        not null,
                         starts_at     timestamptz not null,
                         ends_at       timestamptz not null
);

create table schedule_break (
                                id            bigint generated always as identity primary key,
                                conference_id bigint      not null references conference (id),
                                label         text        not null,
                                starts_at     timestamptz not null,
                                ends_at       timestamptz not null
);
