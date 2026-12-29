-- Solo para bases con ddl-auto=validate (perfil pdn). En dev Hibernate lo crea solo.
ALTER TABLE products ADD COLUMN IF NOT EXISTS cost numeric(38,2);
ALTER TABLE products ADD COLUMN IF NOT EXISTS stock integer;
ALTER TABLE order_products ADD COLUMN IF NOT EXISTS unit_cost numeric(38,2);
ALTER TABLE order_products ADD COLUMN IF NOT EXISTS stock_taken boolean;
