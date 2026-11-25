create table review (
    id         bigserial primary key,
    book_title varchar(150) not null,
    reader     varchar(80)  not null,
    rating     int          not null,
    comment    varchar(500) not null,
    constraint uk_review_book_reader unique (book_title, reader)
);
