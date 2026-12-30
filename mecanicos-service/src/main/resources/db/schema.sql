CREATE TABLE IF NOT EXISTS mecanicos (
    mecanico_id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(255),
    correo VARCHAR(255),
    especialidad VARCHAR(255),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (mecanico_id),
    CONSTRAINT uk_mecanicos_documento UNIQUE (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
