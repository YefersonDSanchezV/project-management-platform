-- MIGRACION DE LA BASE DE DATOS DE ESPAÑOL A INGLES

-- Usuario -> User
ALTER TABLE "User" RENAME TO Users;

ALTER TABLE "User" RENAME COLUMN usuario_id TO user_id;
ALTER TABLE "User" RENAME COLUMN nombre TO name;
ALTER TABLE "User" RENAME COLUMN contrasena_hash TO password_hash;
ALTER TABLE "User" RENAME COLUMN rol TO role;
ALTER TABLE "User" RENAME COLUMN estado_cuenta TO account_status;
ALTER TABLE "User" RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE "User" RENAME COLUMN fecha_ultimo_acceso TO last_login;
ALTER TABLE "User" RENAME COLUMN telefono TO phone;
ALTER TABLE "User" RENAME COLUMN token_reset_password TO reset_password_token;
ALTER TABLE "User" RENAME COLUMN token_expiracion TO token_expiration;


-- Proyecto -> Project
ALTER TABLE Proyecto RENAME TO Project;

ALTER TABLE Project RENAME COLUMN proyecto_id TO project_id;
ALTER TABLE Project RENAME COLUMN nombre TO name;
ALTER TABLE Project RENAME COLUMN descripcion TO description;
ALTER TABLE Project RENAME COLUMN fecha_inicio TO start_date;
ALTER TABLE Project RENAME COLUMN fecha_fin TO end_date;
ALTER TABLE Project RENAME COLUMN estado TO status;
ALTER TABLE Project RENAME COLUMN creador_id TO creator_id;
ALTER TABLE Project RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE Project RENAME COLUMN fecha_modificacion TO updated_at;

-- Tarea -> Task
ALTER TABLE Tarea RENAME TO Task;

ALTER TABLE Task RENAME COLUMN tarea_id TO task_id;
ALTER TABLE Task RENAME COLUMN proyecto_id TO project_id;
ALTER TABLE Task RENAME COLUMN titulo TO title;
ALTER TABLE Task RENAME COLUMN descripcion TO description;
ALTER TABLE Task RENAME COLUMN estado TO status;
ALTER TABLE Task RENAME COLUMN prioridad TO priority;
ALTER TABLE Task RENAME COLUMN responsable_id TO assignee_id;
ALTER TABLE Task RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE Task RENAME COLUMN fecha_vencimiento TO due_date;
ALTER TABLE Task RENAME COLUMN fecha_completacion TO completed_at;
ALTER TABLE Task RENAME COLUMN comentario_abierto TO open_comments;
ALTER TABLE Task RENAME COLUMN etiquetas TO tags;
ALTER TABLE Task RENAME COLUMN archivos_adjuntos TO attachments;

-- Miembros_Proyecto -> Project_Members
ALTER TABLE Miembros_Proyecto RENAME TO Project_Member;

ALTER TABLE Project_Member RENAME COLUMN miembro_proyecto_id TO project_member_id;
ALTER TABLE Project_Member RENAME COLUMN rol_en_proyecto TO project_role;
ALTER TABLE Project_Member RENAME COLUMN fecha_ingreso TO joined_at;
ALTER TABLE Project_Member RENAME COLUMN estado TO active;

-- Comentario -> Comment
ALTER TABLE Comentario RENAME TO Comment;

ALTER TABLE Comment RENAME COLUMN comentario_id TO comment_id;
ALTER TABLE Comment RENAME COLUMN tarea_id TO task_id;
ALTER TABLE Comment RENAME COLUMN autor_id TO author_id;
ALTER TABLE Comment RENAME COLUMN mensaje TO message;
ALTER TABLE Comment RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE Comment RENAME COLUMN fecha_modificacion TO updated_at;
ALTER TABLE Comment RENAME COLUMN estado TO status;

-- Sesion -> Session
ALTER TABLE Sesion RENAME TO Session;

ALTER TABLE Session RENAME COLUMN sesion_id TO session_id;
ALTER TABLE Session RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE Session RENAME COLUMN fecha_expiracion TO expires_at;
ALTER TABLE Session RENAME COLUMN ip_origen TO ip_address;
ALTER TABLE Session RENAME COLUMN dispositivo TO device;

-- Notificacion -> Notification
ALTER TABLE Notificacion RENAME TO Notification;

ALTER TABLE Notification RENAME COLUMN notificacion_id TO notification_id;
ALTER TABLE Notification RENAME COLUMN tipo TO type;
ALTER TABLE Notification RENAME COLUMN mensaje TO message;
ALTER TABLE Notification RENAME COLUMN leido TO is_read;
ALTER TABLE Notification RENAME COLUMN fecha_creacion TO created_at;
ALTER TABLE Notification RENAME COLUMN url_refe TO reference_url;


SELECT column_name
FROM information_schema.columns
WHERE table_name = 'users';

------------------------------------------------------------------------------

UPDATE "User"
SET
  user_id            = usuario_id,
  name               = nombre,
  password_hash      = contrasena_hash,
  status_account     = estado_cuenta,
  date_creation      = fecha_creacion,
  last_access_date   = fecha_ultimo_acceso,
  telephone          = telefono
WHERE user_id IS NULL;

SELECT
  usuario_id, user_id,
  nombre, name,
  telefono, telephone
FROM "User"
LIMIT 10;

ALTER TABLE "User" DROP COLUMN user_id;

ALTER TABLE "User" RENAME COLUMN usuario_id TO user_id;

SELECT
  tc.table_name,
  kcu.column_name,
  ccu.table_name AS foreign_table,
  ccu.column_name AS foreign_column
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
  ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage ccu
  ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY'
  AND ccu.table_name = 'User';

ALTER TABLE "User"
  DROP COLUMN nombre,
  DROP COLUMN contrasena_hash,
  DROP COLUMN estado_cuenta,
  DROP COLUMN fecha_creacion,
  DROP COLUMN fecha_ultimo_acceso,
  DROP COLUMN telefono;

ALTER TABLE "User"
  RENAME COLUMN date_creation TO created_at,
  RENAME COLUMN last_access_date TO last_login,
  RENAME COLUMN status_account TO account_status,
  RENAME COLUMN telephone TO phone;

drop table usuarios