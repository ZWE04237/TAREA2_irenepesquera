-- =====================================================================
--  TAREA 2 - Acceso a Datos (2º DAM) - Curso 2026/2027
--  Script de creación de la BD MySQL: clinica_irenepesquera
--
--  Las tablas se crean en orden de dependencias: ninguna clave foránea
--  hace referencia a una tabla que todavía no exista.
--
--  IMPORTANTE (CU3): las alergias y los medicamentos NO se guardan en la
--  BD; se persisten siempre en ficheros binarios. Por eso la tabla
--  historial_alergia guarda solo el identificador de la alergia (el del
--  fichero binario) sin clave foránea hacia ninguna tabla.
-- =====================================================================

DROP DATABASE IF EXISTS clinica_irenepesquera;
CREATE DATABASE clinica_irenepesquera
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
USE clinica_irenepesquera;

-- ---------------------------------------------------------------------
-- 1. ESPECIALIDAD: especialidades médicas de los cirujanos
--    (identificador + nombre único)
-- ---------------------------------------------------------------------
CREATE TABLE especialidad (
    id      INT          NOT NULL,
    nombre  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_especialidad PRIMARY KEY (id),
    CONSTRAINT uq_especialidad_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

-- Las 8 especialidades indicadas en el enunciado (mismo orden que el
-- enum Especialidades: id = ordinal() + 1)
INSERT INTO especialidad (id, nombre) VALUES
    (1, 'Odontología'),
    (2, 'Fisioterapia'),
    (3, 'Ginecología'),
    (4, 'Cirugía plástica'),
    (5, 'Digestivo'),
    (6, 'Cirugía pediátrica'),
    (7, 'Radiología'),
    (8, 'Geriatría');

-- ---------------------------------------------------------------------
-- 2. EMPLEADO: datos comunes a todos los empleados + credenciales
--    tipo: cada persona tiene un único rol en la clínica
-- ---------------------------------------------------------------------
CREATE TABLE empleado (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(50)   NOT NULL,
    apellidos  VARCHAR(100)  NOT NULL,
    telefono   VARCHAR(15)   NOT NULL,
    email      VARCHAR(100)  NOT NULL,
    nifnie     VARCHAR(9)    NOT NULL,
    direccion  VARCHAR(150)  NOT NULL,
    usuario    VARCHAR(50)   NOT NULL,
    password   VARCHAR(100)  NOT NULL,
    tipo       ENUM('SECRETARIADO', 'ENFERMERIA', 'CIRUJANO') NOT NULL,
    CONSTRAINT pk_empleado PRIMARY KEY (id),
    CONSTRAINT uq_empleado_nifnie UNIQUE (nifnie),
    CONSTRAINT uq_empleado_usuario UNIQUE (usuario),
    -- usuario y contraseña: longitud no nula y sin espacios en blanco
    CONSTRAINT ck_empleado_usuario  CHECK (CHAR_LENGTH(usuario) > 0 AND usuario NOT LIKE '% %'),
    CONSTRAINT ck_empleado_password CHECK (CHAR_LENGTH(password) > 0 AND password NOT LIKE '% %')
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. SECRETARIADO (subtipo de empleado)
-- ---------------------------------------------------------------------
CREATE TABLE secretariado (
    id_empleado        BIGINT  NOT NULL,
    anios_experiencia  INT     NOT NULL DEFAULT 0,
    CONSTRAINT pk_secretariado PRIMARY KEY (id_empleado),
    CONSTRAINT fk_secretariado_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_secretariado_anios CHECK (anios_experiencia >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. ENFERMERIA (subtipo de empleado): categoría A, B o C
-- ---------------------------------------------------------------------
CREATE TABLE enfermeria (
    id_empleado  BIGINT   NOT NULL,
    categoria    CHAR(1)  NOT NULL,
    CONSTRAINT pk_enfermeria PRIMARY KEY (id_empleado),
    CONSTRAINT fk_enfermeria_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_enfermeria_categoria CHECK (categoria IN ('A', 'B', 'C'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 5. CIRUJANO (subtipo de empleado)
-- ---------------------------------------------------------------------
CREATE TABLE cirujano (
    id_empleado  BIGINT  NOT NULL,
    CONSTRAINT pk_cirujano PRIMARY KEY (id_empleado),
    CONSTRAINT fk_cirujano_empleado FOREIGN KEY (id_empleado)
        REFERENCES empleado (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 6. CIRUJANO_ESPECIALIDAD: un cirujano tiene una o varias especialidades
-- ---------------------------------------------------------------------
CREATE TABLE cirujano_especialidad (
    id_cirujano      BIGINT  NOT NULL,
    id_especialidad  INT     NOT NULL,
    CONSTRAINT pk_cirujano_especialidad PRIMARY KEY (id_cirujano, id_especialidad),
    CONSTRAINT fk_cires_cirujano FOREIGN KEY (id_cirujano)
        REFERENCES cirujano (id_empleado) ON DELETE CASCADE,
    CONSTRAINT fk_cires_especialidad FOREIGN KEY (id_especialidad)
        REFERENCES especialidad (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 7. PACIENTE
-- ---------------------------------------------------------------------
CREATE TABLE paciente (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(150)  NOT NULL,   -- nombre completo
    fecha_nac  DATE          NOT NULL,
    telefono   VARCHAR(15)   NOT NULL,
    email      VARCHAR(100)  NOT NULL,
    direccion  VARCHAR(150)  NOT NULL,
    nifnie     VARCHAR(9)    NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uq_paciente_nifnie UNIQUE (nifnie)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 8. HISTORIAL: uno propio por paciente (relación 1 a 1)
-- ---------------------------------------------------------------------
CREATE TABLE historial (
    num_historia  INT           NOT NULL AUTO_INCREMENT,
    descripcion   VARCHAR(500)  NOT NULL,
    id_paciente   BIGINT        NOT NULL,
    CONSTRAINT pk_historial PRIMARY KEY (num_historia),
    CONSTRAINT uq_historial_paciente UNIQUE (id_paciente),
    CONSTRAINT fk_historial_paciente FOREIGN KEY (id_paciente)
        REFERENCES paciente (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 9. HISTORIAL_ALERGIA: alergias (0 o varias) de cada historial
--    id_alergia es el identificador de la alergia guardada en su fichero
--    binario (CU3), por eso NO lleva clave foránea.
-- ---------------------------------------------------------------------
CREATE TABLE historial_alergia (
    id_historial_alergia  BIGINT  NOT NULL AUTO_INCREMENT,
    id_historial          INT     NOT NULL,
    id_alergia            BIGINT  NOT NULL,
    CONSTRAINT pk_historial_alergia PRIMARY KEY (id_historial_alergia),
    CONSTRAINT uq_historial_alergia UNIQUE (id_historial, id_alergia),
    CONSTRAINT fk_histaler_historial FOREIGN KEY (id_historial)
        REFERENCES historial (num_historia) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 10. TRATAMIENTO: individual de cada paciente
-- ---------------------------------------------------------------------
CREATE TABLE tratamiento (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100)  NOT NULL,
    fecha_inicio    DATE          NOT NULL DEFAULT (CURRENT_DATE),
    consentimiento  BOOLEAN       NOT NULL DEFAULT FALSE,
    id_paciente     BIGINT        NOT NULL,
    CONSTRAINT pk_tratamiento PRIMARY KEY (id),
    CONSTRAINT fk_tratamiento_paciente FOREIGN KEY (id_paciente)
        REFERENCES paciente (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 11. CITA: datos comunes de revisiones e intervenciones
--     fecha_hora se muestra en la aplicación como dd/mm/aaaa HH:MM
-- ---------------------------------------------------------------------
CREATE TABLE cita (
    id              BIGINT    NOT NULL AUTO_INCREMENT,
    fecha_hora      DATETIME  NOT NULL,
    anotaciones     TEXT      NULL,      -- la anotación se añade durante la cita
    tipo            ENUM('REVISION', 'INTERVENCION') NOT NULL,
    id_tratamiento  BIGINT    NOT NULL,
    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT fk_cita_tratamiento FOREIGN KEY (id_tratamiento)
        REFERENCES tratamiento (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 12. REVISION (subtipo de cita): un/a enfermero/a añade la anotación
-- ---------------------------------------------------------------------
CREATE TABLE revision (
    id_cita       BIGINT  NOT NULL,
    id_enfermero  BIGINT  NULL,
    CONSTRAINT pk_revision PRIMARY KEY (id_cita),
    CONSTRAINT fk_revision_cita FOREIGN KEY (id_cita)
        REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT fk_revision_enfermero FOREIGN KEY (id_enfermero)
        REFERENCES enfermeria (id_empleado)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 13. INTERVENCION (subtipo de cita)
--     - duración en minutos
--     - siempre 1 enfermero/a
--     - mínimo 1 y máximo 2 cirujanos/as (distintos)
-- ---------------------------------------------------------------------
CREATE TABLE intervencion (
    id_cita       BIGINT  NOT NULL,
    duracion      INT     NOT NULL,
    id_enfermero  BIGINT  NOT NULL,
    id_cirujano1  BIGINT  NOT NULL,
    id_cirujano2  BIGINT  NULL,
    CONSTRAINT pk_intervencion PRIMARY KEY (id_cita),
    CONSTRAINT fk_intervencion_cita FOREIGN KEY (id_cita)
        REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT fk_intervencion_enfermero FOREIGN KEY (id_enfermero)
        REFERENCES enfermeria (id_empleado),
    CONSTRAINT fk_intervencion_cirujano1 FOREIGN KEY (id_cirujano1)
        REFERENCES cirujano (id_empleado),
    CONSTRAINT fk_intervencion_cirujano2 FOREIGN KEY (id_cirujano2)
        REFERENCES cirujano (id_empleado),
    CONSTRAINT ck_intervencion_duracion CHECK (duracion > 0),
    CONSTRAINT ck_intervencion_cirujanos CHECK (id_cirujano2 IS NULL OR id_cirujano2 <> id_cirujano1)
) ENGINE = InnoDB;
