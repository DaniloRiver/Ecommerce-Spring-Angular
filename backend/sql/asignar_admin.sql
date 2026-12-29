-- Convierte en administrador a un usuario ya registrado. Cambiar el email.
UPDATE users SET user_type = 'ADMIN' WHERE email = 'tu-correo@ejemplo.com';
