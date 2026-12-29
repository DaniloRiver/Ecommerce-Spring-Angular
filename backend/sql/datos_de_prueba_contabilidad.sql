-- Datos para probar inventario, ventas y contabilidad. Ejecutar despues de datos_de_prueba.sql.
-- Se puede repetir sin duplicar. No modifica productos que no sean DEMO.
BEGIN;
UPDATE products SET cost = 6.50, stock = 40 WHERE code = 'DEMO-001' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 3.20, stock = 25 WHERE code = 'DEMO-002' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 2.40, stock = 60 WHERE code = 'DEMO-003' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 4.90, stock = 4 WHERE code = 'DEMO-004' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 2.80, stock = 35 WHERE code = 'DEMO-005' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 6.00, stock = 18 WHERE code = 'DEMO-006' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 120.00, stock = 3 WHERE code = 'DEMO-007' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 9.50, stock = 12 WHERE code = 'DEMO-008' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 2.10, stock = 0 WHERE code = 'DEMO-009' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 7.80, stock = 15 WHERE code = 'DEMO-010' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 8.40, stock = 9 WHERE code = 'DEMO-011' AND cost IS NULL AND stock IS NULL;
UPDATE products SET cost = 19.00, stock = 7 WHERE code = 'DEMO-012' AND cost IS NULL AND stock IS NULL;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-07-08 10:15', '2026-07-08 10:15', 'CONFIRMED', 'DEMO-ORDER-1', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-1')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-001', 2), ('DEMO-003', 3)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-07-22 17:40', '2026-07-22 17:40', 'CONFIRMED', 'DEMO-ORDER-2', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-2')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-007', 1)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-08-05 12:05', '2026-08-05 12:05', 'CONFIRMED', 'DEMO-ORDER-3', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-3')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-004', 4), ('DEMO-005', 2)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-08-19 09:30', '2026-08-19 09:30', 'CONFIRMED', 'DEMO-ORDER-4', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-4')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-008', 2), ('DEMO-011', 1)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-09-03 18:20', '2026-09-03 18:20', 'CONFIRMED', 'DEMO-ORDER-5', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-5')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-006', 2), ('DEMO-002', 3)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-09-27 11:10', '2026-09-27 11:10', 'CONFIRMED', 'DEMO-ORDER-6', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-6')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-012', 1), ('DEMO-010', 2)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-10-11 15:55', '2026-10-11 15:55', 'CONFIRMED', 'DEMO-ORDER-7', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-7')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-007', 1), ('DEMO-008', 1)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-11-06 13:25', '2026-11-06 13:25', 'CONFIRMED', 'DEMO-ORDER-8', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-8')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-009', 5), ('DEMO-001', 4), ('DEMO-003', 6)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-11-28 20:00', '2026-11-28 20:00', 'CONFIRMED', 'DEMO-ORDER-9', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-9')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-011', 3), ('DEMO-012', 1)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-12-12 16:45', '2026-12-12 16:45', 'CONFIRMED', 'DEMO-ORDER-10', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-10')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-007', 2), ('DEMO-004', 3), ('DEMO-005', 3)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-12-23 19:10', '2026-12-23 19:10', 'CONFIRMED', 'DEMO-ORDER-11', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-11')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-010', 3), ('DEMO-011', 2), ('DEMO-002', 4)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-12-27 08:50', NULL, 'PENDING', 'DEMO-ORDER-12', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-12')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-001', 1), ('DEMO-006', 1)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
WITH nuevo AS (
    INSERT INTO orders (date_created, confirmed_at, order_state, paypal_payment_id, user_entity_id)
    SELECT '2026-12-15 14:00', NULL, 'CANCELLED', 'DEMO-ORDER-13', (SELECT id FROM users WHERE user_type = 'ADMIN' ORDER BY email = 'admin@tienda.test' DESC, id LIMIT 1)
    WHERE NOT EXISTS (SELECT 1 FROM orders WHERE paypal_payment_id = 'DEMO-ORDER-13')
    RETURNING id)
INSERT INTO order_products (order_entity_id, product_id, product_name, quantity, price, unit_cost, stock_taken)
SELECT nuevo.id, p.id, p.name, l.cantidad, p.price, p.cost, false
FROM nuevo, (VALUES ('DEMO-012', 2)) AS l(codigo, cantidad) JOIN products p ON p.code = l.codigo;
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-07-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-07-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-08-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-08-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-09-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-09-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-10-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-10-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-11-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-11-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-12-01', 'EXPENSE', '[Prueba] Alquiler del local', 90.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-12-01' AND concept = '[Prueba] Alquiler del local');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-07-15', 'EXPENSE', '[Prueba] Publicidad en redes', 20.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-07-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-08-15', 'EXPENSE', '[Prueba] Publicidad en redes', 25.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-08-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-09-15', 'EXPENSE', '[Prueba] Publicidad en redes', 20.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-09-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-10-15', 'EXPENSE', '[Prueba] Publicidad en redes', 30.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-10-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-11-15', 'EXPENSE', '[Prueba] Publicidad en redes', 55.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-11-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-12-15', 'EXPENSE', '[Prueba] Publicidad en redes', 70.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-12-15' AND concept = '[Prueba] Publicidad en redes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-09-10', 'EXPENSE', '[Prueba] Empaques y bolsas', 34.50 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-09-10' AND concept = '[Prueba] Empaques y bolsas');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-12-20', 'EXPENSE', '[Prueba] Envíos a clientes', 48.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-12-20' AND concept = '[Prueba] Envíos a clientes');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-10-25', 'INCOME', '[Prueba] Feria de productos para bebé', 145.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-10-25' AND concept = '[Prueba] Feria de productos para bebé');
INSERT INTO accounting_entries (date, type, concept, amount) SELECT '2026-12-18', 'INCOME', '[Prueba] Envoltura de regalos', 36.00 WHERE NOT EXISTS (SELECT 1 FROM accounting_entries WHERE date = '2026-12-18' AND concept = '[Prueba] Envoltura de regalos');
COMMIT;

-- Para quitar los datos de prueba de este script:
-- DELETE FROM order_products WHERE order_entity_id IN (SELECT id FROM orders WHERE paypal_payment_id LIKE 'DEMO-ORDER-%');
-- DELETE FROM orders WHERE paypal_payment_id LIKE 'DEMO-ORDER-%';
-- DELETE FROM accounting_entries WHERE concept LIKE '[Prueba] %';
-- UPDATE products SET cost = NULL, stock = NULL WHERE code LIKE 'DEMO-%';
