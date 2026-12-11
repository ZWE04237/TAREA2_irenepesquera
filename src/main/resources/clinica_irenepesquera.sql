DROP DATABASE IF EXISTS clinica_irenepesquera;
CREATE DATABASE clinica_irenepesquera CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE clinica_irenepesquera;

CREATE TABLE especialidad (
    id INT NOT NULL,
    nombre VARCHAR(25) NOT NULL,
    CONSTRAINT pk_especialidad PRIMARY KEY (id),
    CONSTRAINT uq_especialidad_nombre UNIQUE (nombre)
);

--INSERT INTO especialidad (id, nombre) VALUES
--(1, 'Odontología'), (2, 'Fisioterapia'), (3, 'Ginecología'), (4, 'Cirugía plástica'),
--(5, 'Digestivo'), (6, 'Cirugía pediátrica'), (7, 'Radiología'), (8, 'Geriatría');

CREATE TABLE empleado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(20) NOT NULL,
    apellidos VARCHAR(50) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(70) NOT NULL,
    nifnie VARCHAR(9) NOT NULL,
    direccion VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL,
    password VARCHAR(50) NOT NULL,
    tipo ENUM('SECRETARIADO', 'ENFERMERIA', 'CIRUJANO') NOT NULL,
    CONSTRAINT pk_empleado PRIMARY KEY (id),
    CONSTRAINT uq_empleado_nifnie UNIQUE (nifnie),
    CONSTRAINT uq_empleado_usuario UNIQUE (usuario)
    );

CREATE TABLE secretariado (
    id_empleado BIGINT NOT NULL,
    anios_experiencia INT NOT NULL DEFAULT 0,
    CONSTRAINT pk_secretariado PRIMARY KEY (id_empleado),
    CONSTRAINT fk_secretariado_empleado FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_secretariado_anios CHECK (anios_experiencia >= 0)
);

CREATE TABLE enfermeria (
    id_empleado BIGINT NOT NULL,
    categoria CHAR(1) NOT NULL,
    CONSTRAINT pk_enfermeria PRIMARY KEY (id_empleado),
    CONSTRAINT fk_enfermeria_empleado FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_enfermeria_categoria CHECK (categoria IN ('A', 'B', 'C'))
);

CREATE TABLE cirujano (
    id_empleado BIGINT NOT NULL,
    CONSTRAINT pk_cirujano PRIMARY KEY (id_empleado),
    CONSTRAINT fk_cirujano_empleado FOREIGN KEY (id_empleado) REFERENCES empleado (id) ON DELETE CASCADE
);

CREATE TABLE cirujanoEspecialidad (
    id_cirujano BIGINT NOT NULL,
    id_especialidad INT NOT NULL,
    CONSTRAINT pk_cirujano_especialidad PRIMARY KEY (id_cirujano, id_especialidad),
    CONSTRAINT fk_cires_cirujano FOREIGN KEY (id_cirujano) REFERENCES cirujano (id_empleado) ON DELETE CASCADE,
    CONSTRAINT fk_cires_especialidad FOREIGN KEY (id_especialidad) REFERENCES especialidad (id)
);

CREATE TABLE paciente (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL, -- nombre completo
    fecha_nac DATE NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(70) NOT NULL,
    direccion VARCHAR(100) NOT NULL,
    nifnie VARCHAR(9) NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uq_paciente_nifnie UNIQUE (nifnie)
);

CREATE TABLE historial (
    num_historial BIGINT NOT NULL AUTO_INCREMENT,
    descripcion VARCHAR(500) NOT NULL,
    id_paciente BIGINT NOT NULL,
    CONSTRAINT pk_historial PRIMARY KEY (num_historial),
    CONSTRAINT uq_historial_paciente UNIQUE (id_paciente),
    CONSTRAINT fk_historial_paciente FOREIGN KEY (id_paciente) REFERENCES paciente (id) ON DELETE CASCADE
);

CREATE TABLE historial_alergia (
    id_historial_alergia BIGINT NOT NULL AUTO_INCREMENT,
    id_historial BIGINT NOT NULL,
    id_alergia BIGINT NOT NULL,
    CONSTRAINT pk_historial_alergia PRIMARY KEY (id_historial_alergia),
    CONSTRAINT uq_historial_alergia UNIQUE (id_historial, id_alergia),
    CONSTRAINT fk_histaler_historial FOREIGN KEY (id_historial) REFERENCES historial (num_historial) ON DELETE CASCADE
);

CREATE TABLE tratamiento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    fecha_inicio DATE NOT NULL DEFAULT (CURRENT_DATE),
    consentimiento BOOLEAN NOT NULL DEFAULT FALSE,
    id_paciente BIGINT NOT NULL,
    CONSTRAINT pk_tratamiento PRIMARY KEY (id),
    CONSTRAINT fk_tratamiento_paciente FOREIGN KEY (id_paciente) REFERENCES paciente (id) ON DELETE CASCADE
);

CREATE TABLE cita (
    id BIGINT NOT NULL AUTO_INCREMENT,
    fecha_hora DATETIME  NOT NULL,
    anotaciones TEXT NULL,
    tipo  ENUM('REVISION', 'INTERVENCION') NOT NULL,
    id_tratamiento BIGINT NOT NULL,
    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT fk_cita_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamiento (id) ON DELETE CASCADE
);

CREATE TABLE revision (
    id_cita BIGINT NOT NULL,
    id_enfermero BIGINT NULL,
    CONSTRAINT pk_revision PRIMARY KEY (id_cita),
    CONSTRAINT fk_revision_cita FOREIGN KEY (id_cita) REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT fk_revision_enfermero FOREIGN KEY (id_enfermero) REFERENCES enfermeria (id_empleado)
);

CREATE TABLE intervencion (
    id_cita BIGINT NOT NULL,
    duracion INT NOT NULL,
    id_enfermero BIGINT NOT NULL,
    id_cirujano1 BIGINT NOT NULL,
    id_cirujano2 BIGINT NULL,
    CONSTRAINT pk_intervencion PRIMARY KEY (id_cita),
    CONSTRAINT fk_intervencion_cita FOREIGN KEY (id_cita) REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT fk_intervencion_enfermero FOREIGN KEY (id_enfermero) REFERENCES enfermeria (id_empleado),
    CONSTRAINT fk_intervencion_cirujano1 FOREIGN KEY (id_cirujano1) REFERENCES cirujano (id_empleado),
    CONSTRAINT fk_intervencion_cirujano2 FOREIGN KEY (id_cirujano2) REFERENCES cirujano (id_empleado),
    CONSTRAINT ck_intervencion_duracion CHECK (duracion > 0),
    CONSTRAINT ck_intervencion_cirujanos CHECK (id_cirujano2 IS NULL OR id_cirujano2 <> id_cirujano1)
);


-- Como necesitamos datos de prueba para testear CU1 y CU2 inserto un perfil de cada aquí

INSERT INTO empleado (id, nombre, apellidos, telefono, email, nifnie, direccion, usuario, password, tipo) VALUES
(1, 'Luis', 'de Blas', '600000001', 'luisdbb@clinica.es', '10000001S', 'Calle Mayor 1', 'luisdbb', 'miP@ss', 'SECRETARIADO'),
(2, 'Patricia', 'González', '600000003', 'patrigc@clinica.es', '10000003V', 'Calle Mayor 3', 'patrigc', 'patri', 'ENFERMERIA'),
(3, 'Sonya', 'Ladowick', '600000006', 'sonya@clinica.es', '10000006C', 'Calle Mayor 6', 'sonya', 'sonya', 'CIRUJANO');

INSERT INTO secretariado (id_empleado, anios_experiencia) VALUES (1, 10);
INSERT INTO enfermeria (id_empleado, categoria) VALUES (2, 'A');
INSERT INTO cirujano (id_empleado) VALUES (3);
INSERT INTO cirujanoEspecialidad (id_cirujano, id_especialidad) VALUES (3, 1), (3, 4);
