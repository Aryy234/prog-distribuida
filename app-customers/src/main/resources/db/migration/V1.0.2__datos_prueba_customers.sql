insert into customer (name, email) values
    ('Ana Torres',     'ana.torres@example.com'),
    ('Luis Paredes',   'luis.paredes@example.com'),
    ('Maria Andrade',  'maria.andrade@example.com'),
    ('Carlos Vera',    'carlos.vera@example.com'),
    ('Sofia Mendoza',  'sofia.mendoza@example.com');

-- status: 0=PLACED, 1=PAID, 2=SHIPPED, 3=DELIVERED, 4=CANCELLED
-- total = suma(precio libro * cantidad) redondeado (precios de prueba de app-books:
--   978-0134685991=45.50, 978-0596009205=29.99, 978-0132350884=39.90)
insert into purchaseorder (placedon, deliveredon, status, total, customer_id) values
    ('2026-11-02 10:15:00', '2026-11-05 16:00:00', 3, 121, 1),
    ('2026-11-20 09:00:00', null,                  2, 40,  1),
    ('2026-12-01 14:30:00', null,                  1, 216, 2),
    ('2026-12-10 18:45:00', null,                  0, 30,  3),
    ('2026-12-12 11:20:00', null,                  4, 80,  4);

insert into lineitem (order_id, idx, quantity, book_isbn) values
    (1, 0, 2, '978-0134685991'),
    (1, 1, 1, '978-0596009205'),
    (2, 0, 1, '978-0132350884'),
    (3, 0, 3, '978-0134685991'),
    (3, 1, 2, '978-0132350884'),
    (4, 0, 1, '978-0596009205'),
    (5, 0, 2, '978-0132350884');
