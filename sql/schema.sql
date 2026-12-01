-- =====================================================================
--  Caso 5: Gestión de Eventos Académicos  ·  MySQL 8+
--  Usuario ADMIN de prueba:  admin@eventos.edu  /  Admin123*
-- =====================================================================
CREATE DATABASE IF NOT EXISTS eventos_academicos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eventos_academicos;

CREATE TABLE IF NOT EXISTS usuarios (
    id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    rol            ENUM('ADMIN','ASISTENTE') NOT NULL DEFAULT 'ASISTENTE',
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS eventos (
    id           INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(150) NOT NULL,
    descripcion  TEXT NULL,
    tipo         ENUM('CONGRESO','TALLER','SEMINARIO') NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin    DATE NOT NULL,
    lugar        VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_eventos_fechas CHECK (fecha_fin >= fecha_inicio),
    INDEX idx_eventos_fechas (fecha_inicio, fecha_fin)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ponentes (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(120) NOT NULL,
    email       VARCHAR(120) NOT NULL,
    institucion VARCHAR(150) NOT NULL,
    biografia   TEXT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ponentes_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sesiones (
    id                 INT UNSIGNED NOT NULL AUTO_INCREMENT,
    evento_id          INT UNSIGNED NOT NULL,
    ponente_id         INT UNSIGNED NOT NULL,
    titulo             VARCHAR(200) NOT NULL,
    fecha_hora_inicio  DATETIME NOT NULL,
    fecha_hora_fin     DATETIME NOT NULL,
    sala               VARCHAR(80) NOT NULL,
    cupo_maximo        INT UNSIGNED NOT NULL,
    cupo_actual        INT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_sesiones_evento  FOREIGN KEY (evento_id)  REFERENCES eventos (id)  ON DELETE CASCADE,
    CONSTRAINT fk_sesiones_ponente FOREIGN KEY (ponente_id) REFERENCES ponentes (id) ON DELETE RESTRICT,
    CONSTRAINT ck_sesiones_horario CHECK (fecha_hora_fin > fecha_hora_inicio),
    CONSTRAINT ck_sesiones_cupo    CHECK (cupo_maximo > 0 AND cupo_actual <= cupo_maximo),
    INDEX idx_sesiones_evento (evento_id),
    INDEX idx_sesiones_ponente_horario (ponente_id, fecha_hora_inicio, fecha_hora_fin)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS registros (
    id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id     INT UNSIGNED NOT NULL,
    sesion_id      INT UNSIGNED NOT NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_registros_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_registros_sesion  FOREIGN KEY (sesion_id)  REFERENCES sesiones (id) ON DELETE CASCADE,
    UNIQUE KEY uk_registro_usuario_sesion (usuario_id, sesion_id),
    INDEX idx_registros_sesion (sesion_id)
) ENGINE=InnoDB;

-- Usuario ADMIN de prueba (BCrypt, costo 12) → contraseña: Admin123*
INSERT INTO usuarios (nombre, email, password_hash, rol)
VALUES ('Administrador', 'admin@eventos.edu',
        '$2a$12$9smTaovJrSd31Ja0a5m4z.0utKfTRoZ/Jes60drDYzStTcL93HusC', 'ADMIN')
ON DUPLICATE KEY UPDATE email = email;
