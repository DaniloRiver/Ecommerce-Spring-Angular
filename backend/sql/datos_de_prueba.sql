-- Datos de prueba. Se puede ejecutar varias veces: no duplica ni modifica lo existente.
-- Las imagenes estan en uploads/demo-*.png. Requiere al menos un usuario ADMIN.
-- Para quitarlos: DELETE FROM products WHERE code LIKE 'DEMO-%';
BEGIN;
INSERT INTO categories (name, date_created, date_updated) SELECT 'Ropa', now(), now() WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Ropa');
INSERT INTO categories (name, date_created, date_updated) SELECT 'Alimentación', now(), now() WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Alimentación');
INSERT INTO categories (name, date_created, date_updated) SELECT 'Paseo y descanso', now(), now() WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Paseo y descanso');
INSERT INTO categories (name, date_created, date_updated) SELECT 'Juguetes', now(), now() WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Juguetes');
INSERT INTO categories (name, date_created, date_updated) SELECT 'Limpieza', now(), now() WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Limpieza');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-001', 'Body de algodón', 'Body de manga corta con broches, talla 0 a 6 meses.', 12.90, 'http://localhost:8085/image/demo-body.png',
       (SELECT min(id) FROM categories WHERE name = 'Ropa'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-001');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-002', 'Gorro tejido con pompón', 'Gorro suave y elástico para recién nacido.', 7.50, 'http://localhost:8085/image/demo-gorro.png',
       (SELECT min(id) FROM categories WHERE name = 'Ropa'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-002');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-003', 'Calcetines, 2 pares', 'Algodón con puño que no aprieta.', 5.90, 'http://localhost:8085/image/demo-calcetines.png',
       (SELECT min(id) FROM categories WHERE name = 'Ropa'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-003');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-004', 'Biberón anticólico 250 ml', 'Tetina de flujo lento y marcas de medida.', 9.80, 'http://localhost:8085/image/demo-biberon.png',
       (SELECT min(id) FROM categories WHERE name = 'Alimentación'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-004');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-005', 'Babero impermeable', 'Fácil de limpiar y con cierre ajustable.', 6.40, 'http://localhost:8085/image/demo-babero.png',
       (SELECT min(id) FROM categories WHERE name = 'Alimentación'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-005');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-006', 'Plato con ventosa y cuchara', 'Se fija a la mesa para evitar derrames.', 11.50, 'http://localhost:8085/image/demo-plato.png',
       (SELECT min(id) FROM categories WHERE name = 'Alimentación'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-006');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-007', 'Carriola plegable', 'Ligera, con capota y freno en ruedas.', 189.00, 'http://localhost:8085/image/demo-carriola.png',
       (SELECT min(id) FROM categories WHERE name = 'Paseo y descanso'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-007');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-008', 'Manta a cuadros', 'Manta abrigadora de 90 x 90 cm.', 18.00, 'http://localhost:8085/image/demo-manta.png',
       (SELECT min(id) FROM categories WHERE name = 'Paseo y descanso'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-008');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-009', 'Sonaja de colores', 'Mango fácil de agarrar, desde los 3 meses.', 4.90, 'http://localhost:8085/image/demo-sonaja.png',
       (SELECT min(id) FROM categories WHERE name = 'Juguetes'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-009');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-010', 'Bloques blandos', 'Tres bloques de tela con figuras.', 14.20, 'http://localhost:8085/image/demo-bloques.png',
       (SELECT min(id) FROM categories WHERE name = 'Juguetes'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-010');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-011', 'Oso de peluche', 'Peluche de 30 cm con lazo.', 16.50, 'http://localhost:8085/image/demo-oso.png',
       (SELECT min(id) FROM categories WHERE name = 'Juguetes'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-011');
INSERT INTO products (code, name, description, price, url_image, category_entity_id, user_entity_id, date_created, date_updated)
SELECT 'DEMO-012', 'Bañera con patito', 'Bañera estable con tapón de desagüe.', 32.00, 'http://localhost:8085/image/demo-banera.png',
       (SELECT min(id) FROM categories WHERE name = 'Limpieza'), (SELECT min(id) FROM users WHERE user_type = 'ADMIN'), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE code = 'DEMO-012');
COMMIT;
