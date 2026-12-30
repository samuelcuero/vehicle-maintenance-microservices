CREATE TABLE IF NOT EXISTS clientes (
    cliente_id BIGINT NOT NULL AUTO_INCREMENT,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    telefono VARCHAR(255),
    correo VARCHAR(255),
    direccion VARCHAR(255),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (cliente_id),
    CONSTRAINT uk_clientes_documento UNIQUE (numero_documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vehiculos (
    vehiculo_id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    placa VARCHAR(20) NOT NULL,
    marca VARCHAR(80) NOT NULL,
    linea VARCHAR(255),
    modelo VARCHAR(255),
    color VARCHAR(255),
    anio INT,
    kilometraje_actual INT,
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (vehiculo_id),
    CONSTRAINT uk_vehiculos_placa UNIQUE (placa),
    INDEX idx_vehiculos_cliente (cliente_id),
    CONSTRAINT fk_vehiculos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(cliente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
