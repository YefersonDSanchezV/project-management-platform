SELECT * from Users;

update public.users set name = 'administrador', status_account = true, telephone = '3027852345' where user_id = 1;
update public.users set password_hash = '$2a$10$tcPvP3UKQPeeJtc6NClKhe/6A5K4jzbmNBmTTmdZoQB9kk8RpM0fS' where user_id = 1;

SELECT column_name
FROM information_schema.columns
WHERE table_name = 'users';

SELECT email, contrasena_hash FROM usuario WHERE email = 'jedasanvil20@gmail.com';

\d users

SELECT
    column_name,
    data_type,
    column_default
FROM information_schema.columns
WHERE table_name = 'users'
  AND column_name = 'user_id';

ALTER TABLE users
ALTER COLUMN user_id
ADD GENERATED ALWAYS AS IDENTITY;

SELECT column_default
FROM information_schema.columns
WHERE table_name = 'users'
  AND column_name = 'user_id';

INSERT INTO users (name, email, password_hash, rol)
VALUES ('Test', 'test@ok.com', 'hash', 'miembro');

ALTER TABLE users
ALTER COLUMN token_reset_password DROP NOT NULL;

ALTER TABLE users
ALTER COLUMN token_expiracion DROP NOT NULL;

ALTER TABLE users
ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE users
ADD COLUMN failed_attempts INT NOT NULL DEFAULT 0,
ADD COLUMN lock_time TIMESTAMP;

ALTER TABLE users
ALTER COLUMN token_reset_password DROP NOT NULL,
ALTER COLUMN token_expiracion DROP NOT NULL;

update users set failed_attempts = 0 WHERE user_id = 1;