CREATE TABLE IF NOT EXISTS producto (
    producto_id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(120) NOT NULL,
    estado VARCHAR(40) NOT NULL DEFAULT 'ACTIVO',
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255),
    observacion VARCHAR(255),
    categoria VARCHAR(80) NOT NULL DEFAULT 'Repuestos',
    unidad_medida VARCHAR(40) NOT NULL DEFAULT 'UNIDAD',
    ubicacion_almacen VARCHAR(80) NOT NULL DEFAULT 'Bodega Principal',
    stock_actual DOUBLE NOT NULL DEFAULT 0,
    saldo_minimo DOUBLE NOT NULL DEFAULT 0,
    saldo_maximo DOUBLE NOT NULL DEFAULT 0,
    precio DOUBLE NOT NULL,
    fecha_creacion VARCHAR(255),
    PRIMARY KEY (producto_id),
    CONSTRAINT uk_producto_codigo UNIQUE (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tipo_servicios (
    tipo_servicio_id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(300),
    precio_base DECIMAL(12,2),
    estado BOOLEAN,
    fecha_creacion DATETIME(6),
    fecha_actualizacion DATETIME(6),
    PRIMARY KEY (tipo_servicio_id),
    CONSTRAINT uk_tipo_servicio_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
