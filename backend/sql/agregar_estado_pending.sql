-- Ejecutar una vez en bases creadas antes de existir el estado PENDING.
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_order_state_check;
ALTER TABLE orders ADD CONSTRAINT orders_order_state_check
    CHECK (order_state IN ('PENDING', 'CANCELLED', 'CONFIRMED'));
