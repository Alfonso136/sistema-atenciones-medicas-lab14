-- ============================================================================
-- Script de inicialización de base de datos (PostgreSQL / H2 compatible)
-- Sistema de Gestión de Atenciones Médicas - Laboratorio N° 14 (IS-388)
-- ============================================================================

CREATE TABLE IF NOT EXISTS personas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    usuario VARCHAR(60) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    persona_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_usuarios_persona FOREIGN KEY (persona_id) REFERENCES personas(id)
);

CREATE TABLE IF NOT EXISTS pacientes (
    id BIGSERIAL PRIMARY KEY,
    persona_id BIGINT NOT NULL UNIQUE,
    rol VARCHAR(20) NOT NULL DEFAULT 'PACIENTE',
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_pacientes_persona FOREIGN KEY (persona_id) REFERENCES personas(id)
);

CREATE TABLE IF NOT EXISTS empleados (
    id BIGSERIAL PRIMARY KEY,
    persona_id BIGINT NOT NULL UNIQUE,
    rol VARCHAR(20) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_empleados_persona FOREIGN KEY (persona_id) REFERENCES personas(id)
);

CREATE TABLE IF NOT EXISTS especialidades (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS medico_especialidad (
    empleado_id BIGINT NOT NULL,
    especialidad_id BIGINT NOT NULL,
    PRIMARY KEY (empleado_id, especialidad_id),
    CONSTRAINT fk_me_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id),
    CONSTRAINT fk_me_especialidad FOREIGN KEY (especialidad_id) REFERENCES especialidades(id)
);

CREATE TABLE IF NOT EXISTS atenciones (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    motivo VARCHAR(500) NOT NULL,
    paciente_id BIGINT NOT NULL,
    empleado_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADA',
    CONSTRAINT fk_atenciones_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
    CONSTRAINT fk_atenciones_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

-- Nota: Al ejecutar la aplicación con Spring Boot, DataInitializer inserta
-- automáticamente los registros de prueba con contraseñas cifradas en BCrypt:
--   admin / Admin123*      (Rol: ADMIN)
--   medico1 / Medico123*   (Rol: MEDICO)
--   medico2 / Medico123*   (Rol: MEDICO)
--   paciente1 / Paciente123* (Rol: PACIENTE)
--   paciente2 / Paciente123* (Rol: PACIENTE)
