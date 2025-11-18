CREATE TYPE rol_enum AS ENUM ('administrador', 'miembro', 'invitado');
CREATE TYPE estado_enum AS ENUM ('activo', 'inactivo', 'suspendido');
CREATE TYPE estado_tarea_enum AS ENUM ('pendiente', 'en progreso', 'completada', 'bloqueada', 'cancelada');
CREATE TYPE prioridad_enum AS ENUM ('baja', 'media', 'alta', 'urgente');
CREATE TYPE rol_proyecto_enum AS ENUM ('administrador', 'miembro');
CREATE TYPE estado_comentario_enum AS ENUM ('visible', 'eliminado');
CREATE TYPE tipo_notificacion_enum AS ENUM ('asignacion', 'comentario', 'cambio estado', 'otros');

CREATE TABLE Usuario (
  usuario_id INT PRIMARY KEY,
  nombre VARCHAR(100),
  email VARCHAR(255),
  contrasena_hash VARCHAR(255),
  rol rol_enum,
  estado_cuenta BOOLEAN,
  fecha_creacion TIMESTAMP,
  fecha_ultimo_acceso TIMESTAMP,
  telefono VARCHAR(255) NULL,
  avatar_url VARCHAR(255) NULL,
  token_reset_password VARCHAR(255) NOT NULL,
  token_expiracion TIMESTAMP NOT NULL
);

CREATE TABLE Proyecto (
  proyecto_id INT PRIMARY KEY,
  nombre VARCHAR(150),
  descripcion TEXT,
  fecha_inicio DATE,
  fecha_fin DATE NULL,
  estado estado_enum,
  creador_id INT NOT NULL,
  fecha_creacion TIMESTAMP,
  fecha_modificacion TIMESTAMP,
  FOREIGN KEY (creador_id) REFERENCES Usuario(usuario_id)
);

CREATE TABLE Tarea (
  tarea_id INT PRIMARY KEY,
  proyecto_id INT NOT NULL,
  titulo VARCHAR(200),
  descripcion TEXT,
  estado estado_tarea_enum,
  prioridad prioridad_enum,
  responsable_id INT NOT NULL,
  fecha_creacion TIMESTAMP,
  fecha_vencimiento TIMESTAMP NULL,
  fecha_completacion TIMESTAMP NULL,
  comentario_abierto INT DEFAULT 0,
  etiquetas VARCHAR(255) NULL,
  archivos_adjuntos JSON NULL,
  FOREIGN KEY (proyecto_id) REFERENCES Proyecto(proyecto_id),
  FOREIGN KEY (responsable_id) REFERENCES Usuario(usuario_id)
);

CREATE TABLE Miembros_Proyecto (
  miembro_proyecto_id INT PRIMARY KEY,
  proyecto_id INT NOT NULL,
  usuario_id INT NOT NULL,
  rol_en_proyecto rol_proyecto_enum,
  fecha_ingreso TIMESTAMP,
  estado BOOLEAN,
  FOREIGN KEY (proyecto_id) REFERENCES Proyecto(proyecto_id),
  FOREIGN KEY (usuario_id) REFERENCES Usuario(usuario_id)
);

CREATE TABLE Comentario (
  comentario_id INT PRIMARY KEY,
  tarea_id INT NOT NULL,
  autor_id INT NOT NULL,
  mensaje TEXT,
  fecha_creacion TIMESTAMP,
  fecha_modificacion TIMESTAMP NOT NULL,
  estado estado_comentario_enum,
  FOREIGN KEY (tarea_id) REFERENCES Tarea(tarea_id),
  FOREIGN KEY (autor_id) REFERENCES Usuario(usuario_id)
);

CREATE TABLE Sesion (
  sesion_id INT PRIMARY KEY,
  usuario_id INT NOT NULL,
  token VARCHAR(500),
  fecha_creacion TIMESTAMP,
  fecha_expiracion TIMESTAMP,
  ip_origen VARCHAR(45),
  dispositivo VARCHAR(255) NOT NULL,
  FOREIGN KEY (usuario_id) REFERENCES Usuario(usuario_id)
);

CREATE TABLE Notificacion (
  notificacion_id INT PRIMARY KEY,
  usuario_id INT NOT NULL,
  tipo tipo_notificacion_enum,
  mensaje TEXT,
  leido BOOLEAN DEFAULT FALSE,
  fecha_creacion TIMESTAMP,
  url_refe VARCHAR(255),
  FOREIGN KEY (usuario_id) REFERENCES Usuario(usuario_id)
);
