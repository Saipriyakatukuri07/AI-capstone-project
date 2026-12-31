-- Book Worm schema. See docs/data-model.md.

create table users (
    id            bigint generated always as identity primary key,
    email         varchar(150) not null unique,
    password_hash varchar(100) not null,
    first_name    varchar(60)  not null,
    last_name     varchar(60)  not null,
    phone         varchar(20),
    role          varchar(10)  not null default 'USER' check (role in ('USER', 'ADMIN')),
    gift_points   integer      not null default 0 check (gift_points >= 0),
    created_at    timestamptz  not null default now()
);

create table addresses (
    id                 bigint generated always as identity primary key,
    user_id            bigint       not null references users (id) on delete cascade,
    first_name         varchar(60)  not null,
    last_name          varchar(60)  not null,
    email              varchar(150) not null,
    address_line       varchar(200) not null,
    city               varchar(80)  not null,
    state              varchar(80)  not null,
    pin                varchar(10)  not null,
    country            varchar(80)  not null default 'India',
    phone_country_code varchar(5)   not null default '+91',
    phone_number       varchar(15)  not null,
    is_default         boolean      not null default false
);
create index idx_addresses_user on addresses (user_id);

create table categories (
    id   bigint generated always as identity primary key,
    name varchar(60) not null unique,
    slug varchar(60) not null unique
);

create table authors (
    id   bigint generated always as identity primary key,
    name varchar(100) not null,
    bio  varchar(1000)
);

create table publishers (
    id   bigint generated always as identity primary key,
    name varchar(100) not null unique
);

create table books (
    id              bigint generated always as identity primary key,
    title           varchar(200)   not null,
    description     varchar(1000),
    author_id       bigint         not null references authors (id),
    publisher_id    bigint         references publishers (id),
    format          varchar(15)    not null check (format in ('PAPERBACK', 'HARDCOVER', 'EBOOK')),
    language        varchar(30)    not null,
    price           numeric(12, 2) not null check (price > 0),
    stock           integer        not null default 0 check (stock >= 0),
    delivery_days   integer        not null default 5 check (delivery_days >= 0),
    copies_sold     integer        not null default 0 check (copies_sold >= 0),
    published_on    date           not null,
    cover_image_url varchar(300)
);
create index idx_books_author on books (author_id);
create index idx_books_title on books (lower(title));
create index idx_books_copies_sold on books (copies_sold desc);
create index idx_books_published_on on books (published_on desc);

create table book_categories (
    book_id     bigint not null references books (id) on delete cascade,
    category_id bigint not null references categories (id) on delete cascade,
    primary key (book_id, category_id)
);
create index idx_book_categories_category on book_categories (category_id);

create table reviews (
    id         bigint generated always as identity primary key,
    book_id    bigint      not null references books (id) on delete cascade,
    user_id    bigint      not null references users (id) on delete cascade,
    rating     smallint    not null check (rating between 1 and 5),
    comment    varchar(100) not null,
    created_at timestamptz not null default now(),
    unique (book_id, user_id)
);

create table wishlist_items (
    user_id  bigint      not null references users (id) on delete cascade,
    book_id  bigint      not null references books (id) on delete cascade,
    added_at timestamptz not null default now(),
    primary key (user_id, book_id)
);

create table followed_authors (
    user_id     bigint      not null references users (id) on delete cascade,
    author_id   bigint      not null references authors (id) on delete cascade,
    followed_at timestamptz not null default now(),
    primary key (user_id, author_id)
);

create table coupons (
    id               bigint generated always as identity primary key,
    code             varchar(30)    not null unique,
    discount_type    varchar(10)    not null check (discount_type in ('FLAT', 'PERCENT')),
    discount_value   numeric(12, 2) not null check (discount_value > 0),
    min_order_amount numeric(12, 2) not null default 0,
    active           boolean        not null default true,
    expires_on       date
);

create table carts (
    id          bigint generated always as identity primary key,
    user_id     bigint      not null unique references users (id) on delete cascade,
    coupon_code varchar(30) references coupons (code),
    updated_at  timestamptz not null default now()
);

create table cart_items (
    id       bigint generated always as identity primary key,
    cart_id  bigint  not null references carts (id) on delete cascade,
    book_id  bigint  not null references books (id),
    quantity integer not null check (quantity > 0),
    unique (cart_id, book_id)
);

create table orders (
    id               bigint generated always as identity primary key,
    user_id          bigint         not null references users (id),
    address_id       bigint         not null references addresses (id) on delete restrict,
    status           varchar(12)    not null check (status in ('PLACED', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    subtotal         numeric(12, 2) not null,
    tax              numeric(12, 2) not null,
    delivery_charge  numeric(12, 2) not null default 0,
    coupon_code      varchar(30),
    discount         numeric(12, 2) not null default 0,
    gift_points_used integer        not null default 0 check (gift_points_used >= 0),
    total            numeric(12, 2) not null check (total >= 0),
    expected_delivery date          not null,
    created_at       timestamptz    not null default now(),
    cancelled_at     timestamptz
);
create index idx_orders_user_created on orders (user_id, created_at desc);

create table order_items (
    id            bigint generated always as identity primary key,
    order_id      bigint         not null references orders (id) on delete cascade,
    book_id       bigint         not null references books (id),
    quantity      integer        not null check (quantity > 0),
    unit_price    numeric(12, 2) not null,
    delivery_date date           not null
);
create index idx_order_items_order on order_items (order_id);
create index idx_order_items_book on order_items (book_id);

create table payments (
    id              bigint generated always as identity primary key,
    order_id        bigint         not null unique references orders (id),
    method          varchar(12)    not null check (method in ('CREDIT_CARD', 'DEBIT_CARD', 'UPI', 'WALLET')),
    status          varchar(10)    not null check (status in ('SUCCESS', 'FAILED', 'REFUNDED')),
    amount          numeric(12, 2) not null,
    card_last4      char(4),
    name_on_card    varchar(100),
    transaction_ref varchar(40)    not null,
    created_at      timestamptz    not null default now()
);

create table gift_point_transactions (
    id         bigint generated always as identity primary key,
    user_id    bigint      not null references users (id) on delete cascade,
    order_id   bigint      references orders (id),
    points     integer     not null check (points <> 0),
    type       varchar(10) not null check (type in ('EARNED', 'REDEEMED', 'REFUNDED')),
    created_at timestamptz not null default now()
);
create index idx_gift_points_user on gift_point_transactions (user_id, created_at desc);
