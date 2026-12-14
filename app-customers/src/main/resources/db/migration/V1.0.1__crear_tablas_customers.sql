create table customer (
    id      bigserial primary key,
    email   varchar(255),
    name    varchar(255),
    version integer not null default 0
);

create table purchaseorder (
    id          bigserial primary key,
    deliveredon timestamp,
    placedon    timestamp,
    status      integer,
    total       integer,
    customer_id bigint references customer (id),
    version     integer not null default 0
);

-- book_isbn referencia a book.isbn, pero ese dato pertenece al microservicio app-books
-- (se valida via cliente REST, no con una FK entre servicios)
create table lineitem (
    order_id  bigint  not null references purchaseorder (id) on delete cascade,
    idx       integer not null,
    quantity  integer,
    book_isbn varchar(255),
    primary key (order_id, idx)
);
