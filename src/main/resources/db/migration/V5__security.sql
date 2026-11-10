create table app_user (
                          id            bigserial primary key,
                          username      varchar(60)  not null unique,
                          password_hash varchar(100) not null,
                          enabled       boolean      not null default true
);

create table user_role (
                           user_id bigint      not null references app_user (id),
                           role    varchar(20) not null,
                           primary key (user_id, role)
);

insert into app_user (id, username, password_hash, enabled) values
                                                                (1, 'user',  '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07Xd0XDMxs.AQ84D6a', true),
                                                                (2, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', true);

insert into user_role (user_id, role) values
                                          (1, 'USER'),
                                          (2, 'USER'),
                                          (2, 'ADMIN');
delete from user_role;
delete from app_user;

insert into app_user (id, username, password_hash, enabled) values
                                                                (1, 'user',  'user123', true),
                                                                (2, 'admin', 'admin123', true);

insert into user_role (user_id, role) values
                                          (1, 'USER'),
                                          (2, 'USER'),
                                          (2, 'ADMIN');
