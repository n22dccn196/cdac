-- ===========================================
-- CLEANED DATABASE SCHEMA (AFTER FIXES)
-- ===========================================

-- Table role
create table role
(
    role_id   bigint auto_increment
        primary key,
    role_name varchar(50) null
);

-- Table account (cleaned)
create table account
(
    account_id         varchar(50)  not null
        primary key,
    account_username   varchar(50)  not null,
    account_password   varchar(255) not null,
    account_role_id    bigint       null,
    reset_token        varchar(255) null,
    reset_token_expiry datetime(6)  null,
    constraint account_ibfk_1
        foreign key (account_role_id) references role (role_id)
);

create index account_role_id
    on account (account_role_id);

-- Table user (cleaned - removed duplicate fields)
create table user
(
    user_id          varchar(50)  not null
        primary key,
    user_name        varchar(100) null,
    user_gender      varchar(10)  null,
    user_address     varchar(255) null,
    user_phone       varchar(20)  null,
    user_bankaccount varchar(50)  null,
    user_email       varchar(100) null,
    user_cccd        varchar(20)  null,
    user_account_id  varchar(50)  null,
    user_status      varchar(255) null,
    constraint user_ibfk_1
        foreign key (user_account_id) references account (account_id)
);

create index user_account_id
    on user (user_account_id);

-- Table product (cleaned)
create table product
(
    product_id                    varchar(50)                        not null
        primary key,
    product_name                  varchar(100)                       null,
    product_image                 varchar(255)                       null,
    product_description           varchar(500)                       null,
    product_address               varchar(255)                       null,
    product_start_price           double                             null,
    product_gap                   double                             null,
    product_status                varchar(50)                        null,
    product_seller_id             varchar(50)                        null,
    product_category              varchar(255)                       null,
    product_amount_time           int                                null,
    product_approved_at           datetime(6)                        null,
    product_commission_approved   bit                                null,
    product_commission_percentage double                             null,
    product_created_date          datetime default CURRENT_TIMESTAMP null,
    constraint product_ibfk_2
        foreign key (product_seller_id) references user (user_id)
);

create index product_seller_id
    on product (product_seller_id);

-- Table auction (cleaned)
create table auction
(
    auction_id         varchar(50)  not null
        primary key,
    auction_status     varchar(20)  null,
    auction_start_time datetime     null,
    auction_employee   varchar(50)  null,
    constraint auction_ibfk_1
        foreign key (auction_id) references product (product_id),
    constraint auction_ibfk_2
        foreign key (auction_employee) references user (user_id)
);

create index auction_employee
    on auction (auction_employee);

-- Table auction_detail (cleaned)
create table auction_detail
(
    auction_detail_id         bigint auto_increment
        primary key,
    auction_detail_time       datetime     null,
    auction_detail_product_id varchar(50)  null,
    auction_detail_price      double       null,
    auction_detail_user_id    varchar(50)  null,
    constraint auction_detail_ibfk_2
        foreign key (auction_detail_product_id) references product (product_id),
    constraint auction_detail_ibfk_3
        foreign key (auction_detail_user_id) references user (user_id)
);

create index auction_detail_product_id
    on auction_detail (auction_detail_product_id);

create index auction_detail_user_id
    on auction_detail (auction_detail_user_id);

-- Table commission_history
create table commission_history
(
    commission_history_id    bigint auto_increment
        primary key,
    product_id               varchar(50)          null,
    requested_by             varchar(50)          null,
    commission_percentage    double               null,
    request_time             datetime             null,
    response_time            datetime             null,
    response_status          varchar(20)          null,
    seller_response          varchar(500)         null,
    admin_note               varchar(500)         null,
    counter_offer_percentage double               null,
    is_active                tinyint(1) default 1 null,
    admin_final_approval     datetime(6)          null,
    final_approval_status    varchar(255)         null,
    constraint commission_history_ibfk_1
        foreign key (product_id) references product (product_id),
    constraint commission_history_ibfk_2
        foreign key (requested_by) references user (user_id)
);

create index product_id
    on commission_history (product_id);

create index requested_by
    on commission_history (requested_by);

-- Table payment_request
create table payment_request
(
    payment_request_id varchar(255)                                                not null
        primary key,
    admin_note         varchar(500)                                                null,
    payment_proof_note varchar(500)                                                null,
    payment_status     enum ('PENDING', 'CONFIRMED', 'REJECTED') default 'PENDING' null,
    processed_time     datetime(6)                                                 null,
    request_time       datetime(6)                                                 null,
    winning_price      double                                                      null,
    processed_by       varchar(255)                                                null,
    product_id         varchar(255)                                                null,
    winner_user_id     varchar(255)                                                null,
    payment_method     varchar(20)                               default 'MANUAL'  null,
    constraint FK9c9ksspobikiiyjjnhsug2pce
        foreign key (winner_user_id) references user (user_id),
    constraint FKe8m1yhybdqpsm2fq3u6o1t7vv
        foreign key (processed_by) references user (user_id),
    constraint FKrl8au6v5mxi6o3qsb89235l4s
        foreign key (product_id) references product (product_id)
);

-- Table winner_transfer
create table winner_transfer
(
    transfer_id        varchar(50)  not null
        primary key,
    product_id         varchar(50)  not null,
    original_winner_id varchar(50)  not null,
    new_winner_id      varchar(50)  not null,
    original_price     double       not null,
    new_price          double       not null,
    transfer_reason    varchar(500) null,
    transfer_time      datetime     not null,
    transferred_by     varchar(50)  not null,
    transfer_order     int          not null,
    constraint fk_winner_transfer_new_winner
        foreign key (new_winner_id) references user (user_id),
    constraint fk_winner_transfer_original_winner
        foreign key (original_winner_id) references user (user_id),
    constraint fk_winner_transfer_product
        foreign key (product_id) references product (product_id),
    constraint fk_winner_transfer_transferred_by
        foreign key (transferred_by) references user (user_id)
);

create index idx_winner_transfer_order
    on winner_transfer (transfer_order);

create index idx_winner_transfer_product_time
    on winner_transfer (product_id, transfer_time);

create index idx_winner_transfer_time
    on winner_transfer (transfer_time);